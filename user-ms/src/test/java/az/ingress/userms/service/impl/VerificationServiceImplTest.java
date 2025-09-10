package az.ingress.userms.service.impl;

import az.ingress.common.exception.ApplicationException;
import az.ingress.userms.model.entity.User;
import az.ingress.userms.model.entity.Verification;
import az.ingress.userms.model.enums.TokenType;
import az.ingress.userms.repository.VerificationRepository;
import az.ingress.userms.service.impl.VerificationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static az.ingress.userms.model.enums.Exceptions.NOT_FOUND;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VerificationServiceImplTest {
    @Mock
    private VerificationRepository verificationRepository;

    @InjectMocks
    private VerificationServiceImpl verificationService;
    private User user;
    @BeforeEach
    void setUp() throws IllegalAccessException, NoSuchFieldException {
        user = new User();
        user.setId(1L);
        user.setFirstName("Rauf");
        user.setLastName("Bayramov");
        user.setEmail("rauf@example.com");
        Field field = VerificationServiceImpl.class.getDeclaredField("EXPIRATION_TIME");
        field.setAccessible(true);
        field.set(verificationService, 3600L); // 1 saat

    }

    @Test
    void sendVerificationEmail() {
        String token = verificationService.sendVerificationEmail(user);

        assertThat(token).isNotBlank();
        verify(verificationRepository, times(1)).save(any(Verification.class));
    }

    @Test
    void getUserByValidToken() {
        String token = UUID.randomUUID().toString();
        Verification verification = new Verification();
        verification.setUser(user);
        verification.setToken(token);
        verification.setType(TokenType.REGISTRATION);
        verification.setIsUsed(false);
        verification.setIsExpired(false);
        verification.setExpirationTime(LocalDateTime.now().plusHours(1));

        when(verificationRepository.getValidToken(token, TokenType.REGISTRATION.name()))
                .thenReturn(Optional.of(verification));

        // when
        User result = verificationService.getUserByValidToken(token, TokenType.REGISTRATION);

        // then
        assertThat(result).isEqualTo(user);
        assertThat(verification.getIsUsed()).isTrue();
        verify(verificationRepository).save(verification);
    }

    @Test
    void getUserByValidToken_tokenNotFound_shouldThrowException() {
        when(verificationRepository.getValidToken("invalid", TokenType.REGISTRATION.name()))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> verificationService.getUserByValidToken("invalid", TokenType.REGISTRATION))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining("exception.not.found");
    }

    @Test
    void generateToken() {
        String token1 = verificationService.generateToken();
        String token2 = verificationService.generateToken();

        assertThat(token1).isNotBlank();
        assertThat(token2).isNotBlank();
        assertThat(token1).isNotEqualTo(token2);
    }
}