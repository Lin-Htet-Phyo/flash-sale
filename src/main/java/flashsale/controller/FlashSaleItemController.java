package flashsale.controller;

import flashsale.dto.request.FlashSaleItemRequest;
import flashsale.dto.response.FlashSaleItemResponse;
import flashsale.exception.ApiResponse;
import flashsale.service.FlashSaleItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/flash-sale-items")
@RequiredArgsConstructor
public class FlashSaleItemController {

    private final FlashSaleItemService flashSaleItemService;

    @PostMapping
    public ApiResponse<FlashSaleItemResponse> addItemToSale(@RequestBody @Valid FlashSaleItemRequest request) {
        FlashSaleItemResponse response = flashSaleItemService.addItemToSale(request);
        return ApiResponse.success(response, "Item successfully added to flash sale campaign");
    }
}
