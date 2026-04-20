package flashsale.controller;

import flashsale.dto.request.ProductRequest;
import flashsale.dto.response.ProductResponse;
import flashsale.exception.ApiResponse;
import flashsale.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ApiResponse<ProductResponse> createProduct(@RequestBody @Valid ProductRequest request) {
        ProductResponse response = productService.createProduct(request);
        return ApiResponse.success(response, "Product created successfully");
    }

    @GetMapping("/{id}")
    public ApiResponse<ProductResponse> getProduct(@PathVariable Long id) {
        return ApiResponse.success(productService.getProductById(id), "Product retrieved");
    }

    @GetMapping
    public ApiResponse<List<ProductResponse>> getAllActiveProducts() {
        return ApiResponse.success(productService.getActiveProducts(), "Active products retrieved");
    }

    @PutMapping("/{id}")
    public ApiResponse<ProductResponse> updateProduct(@PathVariable Long id, @RequestBody @Valid ProductRequest request) {
        return ApiResponse.success(productService.updateProduct(id, request), "Product updated successfully");
    }

    @DeleteMapping("/{id}")
    public ApiResponse<String> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ApiResponse.success(null, "Product deleted successfully");
    }
}