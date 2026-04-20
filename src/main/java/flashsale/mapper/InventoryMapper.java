package flashsale.mapper;

import flashsale.dto.request.InventoryRequest;
import flashsale.dto.response.InventoryResponse;
import flashsale.entity.Inventory;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface InventoryMapper {

    @Mapping(source = "product.id", target = "productId")
    @Mapping(source = "product.name", target = "productName")
    InventoryResponse toResponse(Inventory inventory);

    @Mapping(target = "product", ignore = true)
    Inventory toEntity(InventoryRequest request);

    void updateEntityFromRequest(InventoryRequest request, @MappingTarget Inventory inventory);
}