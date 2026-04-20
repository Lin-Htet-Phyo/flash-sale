package flashsale.dto.response;

import flashsale.enums.OrderStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
public class OrderResponse {

    private Long id;
    private Long userId;
    private Long flashSaleItemId;
    private Long productId;
    private Long flashSaleId;
    private BigDecimal finalPrice;
    private LocalDate orderDate;
    private OrderStatus status;
}