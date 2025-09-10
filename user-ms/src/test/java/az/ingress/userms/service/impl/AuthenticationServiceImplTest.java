package az.ingress.userms.service.impl;

import az.ingress.common.constant.Roles;
import az.ingress.common.exception.ApplicationException;
import az.ingress.common.kafka.UserRegisterDto;
import az.ingress.common.service.JwtService;
import az.ingress.userms.mapper.UserMapper;
import az.ingress.userms.model.dto.LoginRequestDto;
import az.ingress.userms.model.dto.TokenResponseDto;
import az.ingress.userms.model.dto.UserRequestDto;
import az.ingress.userms.model.entity.User;
import az.ingress.userms.model.enums.TokenType;
import az.ingress.userms.producer.KafkaProducer;
import az.ingress.userms.repository.UserRepository;
import az.ingress.userms.service.VerificationService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static az.ingress.userms.model.enums.Exceptions.NOT_FOUND;
import static az.ingress.userms.model.enums.Exceptions.USERNAME_ALREADY_EXISTS;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import org.mockito.ArgumentCaptor;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;
import java.util.Optional;


@ExtendWith(MockitoExtension.class)
class AuthenticationServiceImplTest {
    @InjectMocks
    private AuthenticationServiceImpl service;

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private UserMapper userMapper;
    @Mock private JwtService jwtService;
    @Mock private VerificationService verificationService;
    @Mock
    private KafkaProducer kafkaProducer;
    private static final String TOPIC = "user-registration";

    private User mkUser(Long id, String email, String first, String last, String encodedPwd, boolean active, boolean enabled) {
        User u = new User();
        u.setId(id);
        u.setEmail(email);
        u.setFirstName(first);
        u.setLastName(last);
        u.setPassword(encodedPwd);
        u.setIsActive(active);
        u.setIsEnabled(enabled);
        u.setRole(Roles.STUDENT);
        return u;
    }

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "USER_REGISTRATION_TOPIC", TOPIC);
    }

    @Test
    void createUser_success_flow_sendsKafka_and_savesUser() {
        UserRequestDto req = new UserRequestDto("raufbyrmv8@gmail.com", "123456", "Rauf", "Bayramov");
        when(userRepository.findByEmail(req.email())).thenReturn(Optional.empty());

        User mapped = mkUser(null, req.email(), req.firstName(), req.lastName(), null, true, true);
        when(userMapper.map(req)).thenReturn(mapped);

        when(passwordEncoder.encode("123456")).thenReturn("encrypted");

        User saved = mkUser(10L, req.email(), req.firstName(), req.lastName(), "encrypted", true, true);
        when(userRepository.save(any(User.class))).thenReturn(saved);

        when(verificationService.sendVerificationEmail(any(User.class)))
                .thenReturn("token-123");

        // when
        service.createUser(req);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository, atLeastOnce()).save(userCaptor.capture());
        User toSave = userCaptor.getValue();
        assertThat(toSave.getPassword()).isEqualTo("encrypted");
        assertThat(toSave.getIsEnabled()).isTrue();


        ArgumentCaptor<User> emailArg = ArgumentCaptor.forClass(User.class);
        verify(verificationService).sendVerificationEmail(emailArg.capture());
        assertThat(emailArg.getValue().getEmail()).isEqualTo("raufbyrmv8@gmail.com");


        ArgumentCaptor<UserRegisterDto> dtoCaptor = ArgumentCaptor.forClass(UserRegisterDto.class);
        verify(kafkaProducer).sendUserRegistration(eq(TOPIC), dtoCaptor.capture());
        UserRegisterDto sent = dtoCaptor.getValue();
        assertThat(sent.email()).isEqualTo("raufbyrmv8@gmail.com");
        assertThat(sent.firstName()).isEqualTo("Rauf");
        assertThat(sent.lastName()).isEqualTo("Bayramov");
        assertThat(sent.token()).isEqualTo("token-123");
    }

    @Test
    void createUser_whenEmailExists_throws_USERNAME_ALREADY_EXISTS() {
        UserRequestDto req = new UserRequestDto("raufbyrmv8@gmail.com", "123456", "Rauf", "Bayramov");
        when(userRepository.findByEmail("raufbyrmv8@gmail.com"))
                .thenReturn(Optional.of(new User()));

        assertThatThrownBy(() -> service.createUser(req))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining("exception.username.already.exists");

        verifyNoInteractions(passwordEncoder, userMapper, verificationService, kafkaProducer);
        verify(userRepository, never()).save(any());
    }
    @Test
    void verifyUser() {
        String token = "reg-token";
        User u = mkUser(10L, "raufbyrmv8@gmail.com", "Rauf", "Bayramov", "encrypted", true, false);
        when(verificationService.getUserByValidToken(token, TokenType.REGISTRATION)).thenReturn(u);
        when(userRepository.save(u)).thenReturn(u);

        service.verifyUser(token);

        assertThat(u.getIsEnabled()).isTrue();
        verify(userRepository).save(u);
    }

    @Test
    void login() {
        String username = "raufbyrmv8@gmail.com";
        LoginRequestDto dto = new LoginRequestDto(username, "enc");
        User user = mkUser(7L, username, "Rauf", "Bayramov", "ENC", true, true);

        when(userRepository.findByStatusAndEmailAndIsActiveAndIsEnabled(true, username, true, true))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("enc", "ENC")).thenReturn(true);
        when(jwtService.generateToken(eq(username), any(Map.class))).thenReturn("access-token");
        when(jwtService.generateRefresh(eq(username), any(Map.class))).thenReturn("refresh-token");

        TokenResponseDto tokens = service.login(dto);

        assertThat(tokens.token()).isEqualTo("access-token");
        assertThat(tokens.refreshToken()).isEqualTo("refresh-token");
    }
    @Test
    void login_whenUserNotFound_throws_NOT_FOUND() {
        // given
        String username = "nobody@mail.com";
        LoginRequestDto dto = new LoginRequestDto(username, "pwd");
        when(userRepository.findByStatusAndEmailAndIsActiveAndIsEnabled(true, username, true, true))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.login(dto))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining( "exception.not.found");
    }

    @Test
    void refresh() {
        // given
        String refresh = "refresh-jwt";
        String username = "raufbyrmv8@gmail.com";
        User user = mkUser(9L, username, "Rauf", "Bayramov", "ENC", true, true);

        when(jwtService.getUsername(refresh)).thenReturn(username);
        when(userRepository.findByStatusAndEmailAndIsActiveAndIsEnabled(true, username, true, true))
                .thenReturn(Optional.of(user));
        when(jwtService.generateToken(eq(username), any(Map.class))).thenReturn("access");
        when(jwtService.generateRefresh(eq(username), any(Map.class))).thenReturn("new-refresh");

        TokenResponseDto out = service.refresh(refresh);

        assertThat(out.token()).isEqualTo("access");
        assertThat(out.refreshToken()).isEqualTo("new-refresh");
    }
    @Test
    void refresh_whenUserNotFound_throws_NOT_FOUND() {
        String refresh = "refresh-jwt";
        when(jwtService.getUsername(refresh)).thenReturn("nobody@mail.com");
        when(userRepository.findByStatusAndEmailAndIsActiveAndIsEnabled(true, "nobody@mail.com", true, true))
                .thenReturn(Optional.empty());

        // then
        assertThatThrownBy(() -> service.refresh(refresh))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining("exception.not.found");
    }
}