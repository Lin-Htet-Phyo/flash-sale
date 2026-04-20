package flashsale.service;

import flashsale.entity.*;
import flashsale.enums.OrderStatus;
import flashsale.exception.*;
import flashsale.outbox.payload.OrderEventPayload;
import flashsale.outbox.service.OutboxService;
import flashsale.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final FlashSaleItemRepository flashSaleItemRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final RedisStockService redisStockService;
    private final RedisLockService redisLockService;
    private final OutboxService outboxService;

    @Transactional
    public Order createOrder(Long userId, Long flashSaleItemId) {
        if (!redisLockService.lockUser(userId)) {
            throw new BusinessException("Processing previous request. Please wait.", "RATE_LIMITED");
        }

        try {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new BusinessException("User not found", "USER_NOT_FOUND"));

            FlashSaleItem item = flashSaleItemRepository.findById(flashSaleItemId)
                    .orElseThrow(() -> new BusinessException("Flash sale item not found", "ITEM_NOT_FOUND"));

            FlashSale sale = item.getFlashSale();
            LocalDateTime now = LocalDateTime.now();

            if (now.isBefore(sale.getStartTime()) || now.isAfter(sale.getEndTime())) {
                throw new BusinessException("Flash sale is not active", "FLASH_SALE_NOT_ACTIVE");
            }

            if (orderRepository.existsByUserIdAndOrderDate(userId, LocalDate.now().atStartOfDay())) {
                throw new BusinessException("You have already purchased a flash sale item today", "DAILY_LIMIT_EXCEEDED");
            }

            if (user.getBalance().compareTo(item.getSalePrice()) < 0) {
                throw new BusinessException("Insufficient balance", "INSUFFICIENT_BALANCE");
            }

            if (!redisStockService.tryDecrease(item.getId())) {
                throw new BusinessException("Item sold out (cached)", "SOLD_OUT");
            }

            int updated = flashSaleItemRepository.decreaseStock(item.getId());
            if (updated == 0) {
                redisStockService.rollback(item.getId()); // Sync Redis back
                throw new BusinessException("Item sold out", "SOLD_OUT");
            }

            int balanceUpdated = userRepository.deductBalance(userId, item.getSalePrice());
            if (balanceUpdated == 0) {
                redisStockService.rollback(item.getId());
                throw new BusinessException("Balance deduction failed", "INSUFFICIENT_BALANCE");
            }

            Order order = new Order();
            order.setUser(user);
            order.setStatus(OrderStatus.SUCCESS);
            order.setFlashSaleItem(item);
            order.setOrderDate(LocalDateTime.now());
            order.setFinalPrice(item.getSalePrice());
            order.setProduct(item.getProduct());
            orderRepository.save(order);

            outboxService.saveEvent(
                    "ORDER_CREATED",
                    OrderEventPayload.builder()
                            .orderId(order.getId())
                            .productId(item.getProduct().getId()) // Link to Master Product
                            .userId(userId)
                            .build()
            );

            return order;

        } finally {
            redisLockService.unlockUser(userId);
        }
    }
}