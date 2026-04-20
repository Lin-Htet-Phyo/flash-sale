package flashsale.mapper;

import flashsale.dto.request.FlashSaleRequest;
import flashsale.dto.response.FlashSaleResponse;
import flashsale.entity.FlashSale;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FlashSaleMapper {

    FlashSale toEntity(FlashSaleRequest request);

    FlashSaleResponse toResponse(FlashSale entity);
}