package flashsale.controller;

import flashsale.dto.request.OrderRequest;
import flashsale.dto.response.OrderResponse;
import flashsale.entity.Order;
import flashsale.exception.ApiResponse;
import flashsale.mapper.OrderMapper;
import flashsale.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final OrderMapper orderMapper;

    @PostMapping
    public ApiResponse<OrderResponse> createOrder(@RequestBody @Valid OrderRequest request) {
        Order order = orderService.createOrder(
                request.getUserId(),
                request.getFlashSaleItemId()
        );

        return ApiResponse.success(
                orderMapper.toResponse(order),
                "Flash sale order placed successfully"
        );
    }
}