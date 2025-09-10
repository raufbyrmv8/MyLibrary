package az.ingress.userms.mapper;

import az.ingress.userms.model.dto.UserRequestDto;
import az.ingress.userms.model.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {
    @Mapping(target = "role", constant = "STUDENT")
    @Mapping(target = "isEnabled", constant = "false")
    @Mapping(target = "isActive", constant = "true")
    @Mapping(target = "password", ignore = true)
    User map(UserRequestDto userRequestDto);
}
