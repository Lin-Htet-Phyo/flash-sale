package flashsale.mapper;

import flashsale.dto.request.ProductRequest;
import flashsale.dto.response.ProductResponse;
import flashsale.entity.Product;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    Product toEntity(ProductRequest request);

    ProductResponse toResponse(Product product);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void update(ProductRequest request, @MappingTarget Product product);
}