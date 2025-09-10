package az.ingress.userms.service.impl;

import az.ingress.common.constant.Roles;
import az.ingress.common.exception.ApplicationException;
import az.ingress.common.kafka.UserResetPasswordDto;
import az.ingress.common.service.JwtService;
import az.ingress.userms.mapper.UserMapper;
import az.ingress.userms.model.dto.ChangePasswordDto;
import az.ingress.userms.model.dto.ResetPasswordDto;
import az.ingress.userms.model.entity.User;
import az.ingress.userms.model.entity.Verification;
import az.ingress.userms.model.enums.TokenType;
import az.ingress.userms.producer.KafkaProducer;
import az.ingress.userms.repository.UserRepository;
import az.ingress.userms.repository.VerificationRepository;
import az.ingress.userms.service.VerificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static az.ingress.userms.model.enums.Exceptions.TOKEN_NOT_FOUND_EXCEPTION;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PasswordServiceImplTest {
    @InjectMocks
    private PasswordServiceImpl service;
    @Mock
    private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @Mock private VerificationRepository tokenRepository;
    @Mock
    private KafkaProducer kafkaProducer;
    private static final String TOPIC = "reset-password";
    private Verification buildVerification(Long userId, boolean isExpired) {
        User u = new User();
        try {
            User.class.getMethod("setId", Long.class).invoke(u, userId);
        } catch (Exception ignored) {
            try {
                var f = User.class.getDeclaredField("id");
                f.setAccessible(true);
                f.set(u, userId);
            } catch (Exception e) { }
        }

        Verification v = Verification.builder()
                .token("tkn-123")
                .user(u)
                .type(TokenType.PASSWORD_RESET)
                .isUsed(false)
                .isExpired(isExpired)
                .build();
        return v;
    }
    private User mkUser(Long id, String email, String first, String last) {
        User u = new User();
        u.setId(id); u.setEmail(email); u.setFirstName(first); u.setLastName(last);
        u.setIsActive(true); u.setIsEnabled(true);
        return u;
    }
    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "RESET_PASSWORD_TOPIC", TOPIC);
        ReflectionTestUtils.setField(service, "PASSWORD_RESET_EXPIRATION_TIME", 900L);
    }

    @Test
    void changePassword() {
        ChangePasswordDto dto = new ChangePasswordDto("12345","123456","123456");
        String token = "Bearer abc.def.ghi";
        String extracted = "abc.def.ghi";
        String email = "raufbyrmv8@gmail.com";

        User existing = new User();
        existing.setEmail(email);
        existing.setPassword("ENC_OLD");
        existing.setIsActive(true);
        existing.setIsEnabled(true);

        when(jwtService.getUsername(extracted)).thenReturn(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches("12345", "ENC_OLD")).thenReturn(true);
        when(passwordEncoder.encode("123456")).thenReturn("ENC_NEW");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        service.changePassword(dto,token);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User saved = userCaptor.getValue();
        assertThat(saved.getPassword()).isEqualTo("ENC_NEW");
        verify(passwordEncoder).matches("12345", "ENC_OLD");

    }
    @Test
    void changePassword_userNotFound_throws_NOT_FOUND() {
        // given
        ChangePasswordDto dto = new ChangePasswordDto("old", "new123", "new123");
        String token = "Bearer abc.def";
        String extracted = "abc.def";
        String email = "notfound@mail.com";

        when(jwtService.getUsername(extracted)).thenReturn(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.changePassword(dto, token))
                .isInstanceOf(ApplicationException.class)
                .hasMessage("exception.not.found");
    }
    @Test
    void changePassword_wrongOldPassword_throws_PASSWORD_IS_INCORRECT_EXCEPTION() {
        // given
        ChangePasswordDto dto = new ChangePasswordDto("wrong", "new123", "new123");
        String token = "Bearer abc.def";
        String extracted = "abc.def";
        String email = "rauf@mail.com";

        User user = new User();
        user.setEmail(email);
        user.setPassword("ENC_OLD");

        when(jwtService.getUsername(extracted)).thenReturn(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "ENC_OLD")).thenReturn(false);

        assertThatThrownBy(() -> service.changePassword(dto, token))
                .isInstanceOf(ApplicationException.class)
                .hasMessage("exception.password.is.not.correct");
    }

    @Test
    void changePassword_newPasswordsDoNotMatch_throwsException() {
        ChangePasswordDto dto = new ChangePasswordDto("old123", "new123", "DIFFERENT");
        String token = "Bearer abc.def";
        String extracted = "abc.def";
        String email = "rauf@mail.com";

        User user = new User();
        user.setEmail(email);
        user.setPassword("ENC_OLD");

        when(jwtService.getUsername(extracted)).thenReturn(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("old123", "ENC_OLD")).thenReturn(true);

        assertThatThrownBy(() -> service.changePassword(dto, token))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining("exception.password.mismatch");
    }
    @Test
    void forgetPassword_userFound_savesToken_and_sendsKafka() {
        String email = "user@mail.com";
        User user = mkUser(1L, email, "Rauf", "Bayramov");
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

        String fixed = "00000000-0000-0000-0000-000000000001";
        UUID fixedUuid = UUID.fromString(fixed);

        try (MockedStatic<UUID> mocked = Mockito.mockStatic(UUID.class)) {
            mocked.when(UUID::randomUUID).thenReturn(fixedUuid);

            service.forgetPassword(email);

            verify(tokenRepository).save(argThat(v ->
                    fixed.equals(v.getToken())
                            && user.equals(v.getUser())
                            && v.getType() == TokenType.PASSWORD_RESET
                            && !v.getIsUsed() && !v.getIsExpired()
            ));

            verify(kafkaProducer).sendPasswordResetMessage(eq(TOPIC),
                    argThat(d -> email.equals(d.email())
                            && "Rauf".equals(d.firstName())
                            && "Bayramov".equals(d.lastName())
                            && fixed.equals(d.token())
                    )
            );
        }
    }
    @Test
    void forgetPassword_userNotFound_doesNothing() {
        String email = "absent@mail.com";
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        service.forgetPassword(email);

        verify(tokenRepository, never()).save(any());
        verify(kafkaProducer, never()).sendPasswordResetMessage(anyString(), any());
    }
    @Test
    void setNewPassword_success_updatesPassword_andSavesToken() {
        String token = "tkn-123";
        ResetPasswordDto dto = new ResetPasswordDto("newPass", "newPass");

        Verification passToken = buildVerification(1L, false);

        User user = passToken.getUser();

        when(tokenRepository.getValidToken(token, TokenType.PASSWORD_RESET.name()))
                .thenReturn(Optional.of(passToken));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("newPass")).thenReturn("ENC_newPass");

        // when
        service.setNewPassword(token, dto);

        // then
        assertEquals("ENC_newPass", user.getPassword());
        verify(tokenRepository).save(passToken);
        verify(userRepository).save(user);

        verifyNoInteractions(jwtService, kafkaProducer);
    }
    @Test
    void setNewPassword_tokenNotFound_throwsApplicationException() {
        String token = "missing";
        ResetPasswordDto dto = new ResetPasswordDto("a", "a");

        when(tokenRepository.getValidToken(token, TokenType.PASSWORD_RESET.name()))
                .thenReturn(Optional.empty());

        ApplicationException ex = assertThrows(ApplicationException.class,
                () -> service.setNewPassword(token, dto));

        verify(tokenRepository, never()).save(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void setNewPassword_tokenExpired_throwsApplicationException() {
        String token = "tkn-123";
        ResetPasswordDto dto = new ResetPasswordDto("a", "a");

        Verification passToken = buildVerification(1L, true);
        when(tokenRepository.getValidToken(token, TokenType.PASSWORD_RESET.name()))
                .thenReturn(Optional.of(passToken));

        ApplicationException ex = assertThrows(ApplicationException.class,
                () -> service.setNewPassword(token, dto));

        verify(userRepository, never()).findById(any());
        verify(userRepository, never()).save(any());
        verify(tokenRepository, never()).save(any());
    }

}