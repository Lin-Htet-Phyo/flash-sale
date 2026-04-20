package flashsale.service;

import flashsale.dto.request.FlashSaleItemRequest;
import flashsale.dto.request.FlashSaleRequest;
import flashsale.dto.response.FlashSaleItemResponse;
import flashsale.dto.response.FlashSaleResponse;
import flashsale.entity.FlashSale;
import flashsale.entity.FlashSaleItem;
import flashsale.entity.Product;
import flashsale.exception.BusinessException;
import flashsale.mapper.FlashSaleItemMapper;
import flashsale.mapper.FlashSaleMapper;
import flashsale.repository.FlashSaleItemRepository;
import flashsale.repository.FlashSaleRepository;
import flashsale.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FlashSaleService {

    private final FlashSaleRepository flashSaleRepository;
    private final FlashSaleItemRepository flashSaleItemRepository;
    private final ProductRepository productRepository;
    private final FlashSaleMapper flashSaleMapper;
    private final FlashSaleItemMapper itemMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String CACHE_KEY = "flashsale:active:items";

    @Transactional
    public FlashSaleResponse createFlashSale(FlashSaleRequest request) {
        FlashSale sale = flashSaleMapper.toEntity(request);
        sale.setActive(true);
        FlashSale saved = flashSaleRepository.save(sale);
        return flashSaleMapper.toResponse(saved);
    }

    @Transactional
    public FlashSaleItemResponse addItemToSale(FlashSaleItemRequest request) {
        FlashSale sale = flashSaleRepository.findById(request.getFlashSaleId())
                .orElseThrow(() -> new BusinessException("Flash sale not found", "SALE_NOT_FOUND"));

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new BusinessException("Product not found", "PRODUCT_NOT_FOUND"));

        FlashSaleItem item = FlashSaleItem.builder()
                .flashSale(sale)
                .product(product)
                .salePrice(request.getSalePrice())
                .initialStock(request.getInitialStock())
                .availableStock(request.getInitialStock())
                .build();

        redisTemplate.delete(CACHE_KEY);

        return itemMapper.toResponse(flashSaleItemRepository.save(item));
    }

    public List<FlashSaleItemResponse> getActiveFlashSaleItems() {
        @SuppressWarnings("unchecked")
        List<FlashSaleItemResponse> cached = (List<FlashSaleItemResponse>) redisTemplate.opsForValue().get(CACHE_KEY);

        if (cached != null) {
            return cached;
        }

        List<FlashSaleItemResponse> items = flashSaleItemRepository
                .findActiveFlashSaleItems(LocalDateTime.now())
                .stream()
                .map(itemMapper::toResponse)
                .toList();

        redisTemplate.opsForValue().set(CACHE_KEY, items, Duration.ofSeconds(10));

        return items;
    }

}