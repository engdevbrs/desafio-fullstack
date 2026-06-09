package cl.previred.users.mapper;

import cl.previred.users.domain.dto.UserRequest;
import cl.previred.users.domain.dto.UserResponse;
import cl.previred.users.domain.dto.UserUpdateRequest;
import cl.previred.users.domain.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "contrasena", ignore = true)
    User toEntity(UserRequest request);

    UserResponse toResponse(User user);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "contrasena", ignore = true)
    void updateEntity(UserUpdateRequest request, @MappingTarget User user);
}
