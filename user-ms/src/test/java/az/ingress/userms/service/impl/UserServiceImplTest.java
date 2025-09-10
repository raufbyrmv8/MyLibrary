package az.ingress.userms.service.impl;

import az.ingress.common.exception.ApplicationException;
import az.ingress.userms.model.dto.UserResponseDto;
import az.ingress.userms.model.entity.User;
import az.ingress.userms.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static az.ingress.userms.model.enums.Exceptions.NOT_FOUND;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {
    @Mock
    private UserRepository userRepository;
    @InjectMocks
    private UserServiceImpl userService;

    private User user;
    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setFirstName("Rauf");
        user.setLastName("Bayramov");
        user.setEmail("rauf@example.com");
    }

    @Test
    void getUserDetailsById() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserResponseDto dto = userService.getUserDetailsById(1L);

        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.name()).isEqualTo("Rauf");
        assertThat(dto.surname()).isEqualTo("Bayramov");
        assertThat(dto.email()).isEqualTo("rauf@example.com");
    }
    @Test
    void getUserDetailsById_userNotFound_shouldThrowException() {
        when(userRepository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserDetailsById(2L))
                .isInstanceOf(ApplicationException.class)
                .hasMessageContaining("exception.not.found");
    }
}