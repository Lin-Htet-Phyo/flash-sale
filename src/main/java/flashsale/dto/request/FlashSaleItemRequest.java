package flashsale.dto.request;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class FlashSaleItemRequest {

    @NotNull
    private Long flashSaleId;

    @NotNull
    private Long productId;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal salePrice;

    @NotNull
    @Min(1)
    private Integer initialStock;
}