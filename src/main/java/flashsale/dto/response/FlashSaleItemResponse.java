package flashsale.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class FlashSaleItemResponse {

    private Long id;
    private Long flashSaleId;
    private Long productId;
    private BigDecimal salePrice;
    private Integer availableStock;
}