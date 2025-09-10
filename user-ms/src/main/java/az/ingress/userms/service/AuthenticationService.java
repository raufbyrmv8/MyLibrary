package az.ingress.userms.service;

import az.ingress.userms.model.dto.LoginRequestDto;
import az.ingress.userms.model.dto.TokenResponseDto;
import az.ingress.userms.model.dto.UserRequestDto;

public interface AuthenticationService {
    void createUser(UserRequestDto userRequestDto);
    void verifyUser(String token);
    TokenResponseDto login(LoginRequestDto dto);
    TokenResponseDto refresh(String refreshToken);
}
