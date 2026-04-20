package flashsale.service;

import flashsale.dto.request.FlashSaleItemRequest;
import flashsale.dto.response.FlashSaleItemResponse;
import flashsale.entity.FlashSale;
import flashsale.entity.FlashSaleItem;
import flashsale.entity.Product;
import flashsale.exception.BusinessException;
import flashsale.mapper.FlashSaleItemMapper;
import flashsale.repository.FlashSaleItemRepository;
import flashsale.repository.FlashSaleRepository;
import flashsale.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlashSaleItemService {

    private final FlashSaleItemRepository flashSaleItemRepository;
    private final FlashSaleRepository flashSaleRepository;
    private final ProductRepository productRepository;
    private final FlashSaleItemMapper flashSaleItemMapper;

    @Transactional
    @CacheEvict(value = "flashsale_items", allEntries = true)
    public FlashSaleItemResponse addItemToSale(FlashSaleItemRequest request) {
        log.info("Adding Product ID {} to Flash Sale ID {}", request.getProductId(), request.getFlashSaleId());

        FlashSale sale = flashSaleRepository.findById(request.getFlashSaleId())
                .orElseThrow(() -> new BusinessException("Flash sale campaign not found", "SALE_NOT_FOUND"));

        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new BusinessException("Product not found", "PRODUCT_NOT_FOUND"));

        FlashSaleItem item = FlashSaleItem.builder()
                .flashSale(sale)
                .product(product)
                .salePrice(request.getSalePrice())
                .initialStock(request.getInitialStock())
                .availableStock(request.getInitialStock())
                .build();

        FlashSaleItem savedItem = flashSaleItemRepository.save(item);
        return flashSaleItemMapper.toResponse(savedItem);
    }
}
