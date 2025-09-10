package az.ingress.userms.controller;

import az.ingress.userms.model.dto.UserResponseDto;
import az.ingress.userms.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
        objectMapper = new ObjectMapper().findAndRegisterModules();
    }

    @Test
    void getUserDetailsById() throws Exception {
        Long id = 1L;
        UserResponseDto response = new UserResponseDto(
                id,
                "Ali",
                "Valiyev",
                "ali@example.com"
        );

        when(userService.getUserDetailsById(eq(id))).thenReturn(response);

        mockMvc.perform(
                        get("/api/v1/users/info/{id}", id)
                                .accept(MediaType.APPLICATION_JSON)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Ali"))
                .andExpect(jsonPath("$.surname").value("Valiyev"))
                .andExpect(jsonPath("$.email").value("ali@example.com"));

        verify(userService, times(1)).getUserDetailsById(eq(id));
    }
}