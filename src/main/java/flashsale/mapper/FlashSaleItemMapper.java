package flashsale.mapper;

import flashsale.dto.response.FlashSaleItemResponse;
import flashsale.entity.FlashSaleItem;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface FlashSaleItemMapper {
    @Mapping(source = "flashSale.id", target = "flashSaleId")
    @Mapping(source = "product.id", target = "productId")
    FlashSaleItemResponse toResponse(FlashSaleItem entity);
}