package flashsale.service;

import flashsale.dto.request.InventoryRequest;
import flashsale.dto.response.InventoryResponse;
import flashsale.entity.Inventory;
import flashsale.entity.Product;
import flashsale.exception.BusinessException;
import flashsale.mapper.InventoryMapper;
import flashsale.repository.InventoryRepository;
import flashsale.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;
    private final InventoryMapper inventoryMapper;

    @Transactional
    public InventoryResponse initializeInventory(Long productId, Integer initialStock) {
        if (inventoryRepository.existsById(productId)) {
            throw new BusinessException("Inventory already exists", "INVENTORY_EXISTS");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("Product not found", "PRODUCT_NOT_FOUND"));

        Inventory inventory = new Inventory();
        inventory.setProduct(product);
        inventory.setAvailableStock(initialStock);

        inventoryRepository.save(inventory);

        return inventoryMapper.toResponse(inventory);
    }

    @Transactional
    public InventoryResponse updateStock(InventoryRequest request) {
        Inventory inventory = inventoryRepository.findById(request.getProductId())
                .orElseThrow(() -> new BusinessException("Inventory record not found. Please initialize first.", "INVENTORY_NOT_FOUND"));

        inventoryMapper.updateEntityFromRequest(request, inventory);

        return inventoryMapper.toResponse(inventoryRepository.save(inventory));
    }

    public InventoryResponse getStock(Long productId) {
        Inventory inventory = inventoryRepository.findById(productId)
                .orElseThrow(() -> new BusinessException("Inventory record not found", "INVENTORY_NOT_FOUND"));
        return inventoryMapper.toResponse(inventory);
    }
}