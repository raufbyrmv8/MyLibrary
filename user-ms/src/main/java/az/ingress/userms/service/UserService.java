package az.ingress.userms.service;

import az.ingress.userms.model.dto.UserResponseDto;

public interface UserService {
    UserResponseDto getUserDetailsById(Long id);
}
