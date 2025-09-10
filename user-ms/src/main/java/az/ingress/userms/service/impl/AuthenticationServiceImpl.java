package az.ingress.userms.service.impl;

import az.ingress.common.kafka.UserRegisterDto;
import az.ingress.common.exception.ApplicationException;
import az.ingress.common.service.JwtService;
import az.ingress.userms.mapper.UserMapper;
import az.ingress.userms.model.dto.LoginRequestDto;
import az.ingress.userms.model.dto.TokenResponseDto;
import az.ingress.userms.model.dto.UserRequestDto;
import az.ingress.userms.model.entity.User;
import az.ingress.userms.model.enums.TokenType;
import az.ingress.userms.producer.KafkaProducer;
import az.ingress.userms.repository.UserRepository;
import az.ingress.userms.service.AuthenticationService;
import az.ingress.userms.service.VerificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

import static az.ingress.userms.model.enums.Exceptions.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final JwtService jwtService;
    private final VerificationService verificationService;
    private final KafkaProducer kafkaProducer;

    @Value("${kafka.topic.user-registration}")
    private String USER_REGISTRATION_TOPIC;
    @Override
    public void createUser(UserRequestDto userRequestDto) {
        userRepository.findByEmail(userRequestDto.email())
                .ifPresent(u -> {
                    throw new ApplicationException(USERNAME_ALREADY_EXISTS);
                });
        User user = userMapper.map(userRequestDto);
        user.setPassword(passwordEncoder.encode(userRequestDto.password()));
        user.setIsEnabled(true);
        userRepository.save(user);
        String registrationToken = verificationService.sendVerificationEmail(user);
        log.info("VERIFY LINK: http://localhost:8083/api/v1/auth/verify?token={}", registrationToken);
        kafkaProducer.sendUserRegistration(USER_REGISTRATION_TOPIC, new UserRegisterDto(user.getEmail(),user.getFirstName(),user.getLastName(), registrationToken));
    }

    @Override
    public void verifyUser(String token) {
        User user = verificationService.getUserByValidToken(token, TokenType.REGISTRATION);
        user.setIsEnabled(true);
        userRepository.save(user);
    }

    @Override
    public TokenResponseDto login(LoginRequestDto dto) {
        User user = getUserByUsername(dto.username());

        if (!passwordEncoder.matches(dto.password(), user.getPassword())){
            throw new ApplicationException(BAD_CREDENTIALS);
        }

        String access = jwtService.generateToken(user.getEmail(), generateClaims(user));
        String refresh = jwtService.generateRefresh(user.getEmail(), generateRefreshClaims(user));
        return new TokenResponseDto(access, refresh);
    }

    @Override
    public TokenResponseDto refresh(String refreshToken) {
        String username = jwtService.getUsername(refreshToken);
        User user = getUserByUsername(username);

        String access = jwtService.generateToken(user.getEmail(), generateClaims(user));
        String refresh = jwtService.generateRefresh(user.getEmail(), generateRefreshClaims(user));
        return new TokenResponseDto(access, refresh);
    }

    private User getUserByUsername(String username){
        return userRepository.findByStatusAndEmailAndIsActiveAndIsEnabled(true,username,true,true)
                .orElseThrow(() -> new ApplicationException(NOT_FOUND, username));
    }
    private Map<String, Object> generateClaims(User user) {
        return Map.of("role", user.getRole().name(), "username", user.getEmail(), "userId", user.getId());
    }

    private Map<String, Object> generateRefreshClaims(User user) {
        return Map.of("username", user.getEmail(), "userId", user.getId());
    }
}
