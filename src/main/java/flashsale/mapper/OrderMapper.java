package flashsale.mapper;

import flashsale.dto.response.OrderResponse;
import flashsale.entity.Order;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "flashSaleItem.id", target = "flashSaleItemId")
    @Mapping(source = "flashSaleItem.product.id", target = "productId")
    OrderResponse toResponse(Order order);
}