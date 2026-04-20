package flashsale.mapper;

import flashsale.dto.request.UserRequest;
import flashsale.dto.response.UserResponse;
import flashsale.entity.User;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface UserMapper {

    User toEntity(UserRequest request);

    UserResponse toResponse(User user);

}