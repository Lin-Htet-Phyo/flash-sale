package flashsale.controller;

import flashsale.dto.request.FlashSaleRequest;
import flashsale.dto.response.FlashSaleItemResponse;
import flashsale.dto.response.FlashSaleResponse;
import flashsale.exception.ApiResponse;
import flashsale.service.FlashSaleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/flash-sales")
@RequiredArgsConstructor
public class FlashSaleController {

    private final FlashSaleService flashSaleService;

    @PostMapping
    public ApiResponse<FlashSaleResponse> createFlashSale(@RequestBody @Valid FlashSaleRequest request) {
        FlashSaleResponse response = flashSaleService.createFlashSale(request);
        return ApiResponse.success(response, "Flash sale campaign created successfully");
    }

    @GetMapping("/active-items")
    public ApiResponse<List<FlashSaleItemResponse>> getActiveItems() {
        List<FlashSaleItemResponse> response = flashSaleService.getActiveFlashSaleItems();
        return ApiResponse.success(response, "Active flash sale items retrieved");
    }

}