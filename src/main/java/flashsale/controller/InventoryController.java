package flashsale.controller;

import flashsale.dto.request.InventoryRequest;
import flashsale.dto.response.InventoryResponse;
import flashsale.exception.ApiResponse;
import flashsale.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping("/{productId}/initialize")
    public ApiResponse<InventoryResponse> initializeInventory(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "0") Integer initialStock) {

        InventoryResponse response = inventoryService.initializeInventory(productId, initialStock);
        return ApiResponse.success(response, "Inventory initialized successfully");
    }

    @PostMapping("/update")
    public ApiResponse<InventoryResponse> updateInventory(@RequestBody @Valid InventoryRequest request) {
        InventoryResponse response = inventoryService.updateStock(request);
        return ApiResponse.success(response, "Inventory updated successfully");
    }

    @GetMapping("/{productId}")
    public ApiResponse<InventoryResponse> getInventory(@PathVariable Long productId) {
        InventoryResponse response = inventoryService.getStock(productId);
        return ApiResponse.success(response, "Inventory retrieved successfully");
    }
}