package az.ingress.userms.controller;

import az.ingress.userms.model.dto.ChangePasswordDto;
import az.ingress.userms.model.dto.ResetPasswordDto;
import az.ingress.userms.service.PasswordService;
import com.fasterxml.jackson.core.JsonProcessingException;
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

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PasswordControllerTest {
    @Mock
    private PasswordService passwordService;

    @InjectMocks
    private PasswordController passwordController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(passwordController).build();
        objectMapper = new ObjectMapper().findAndRegisterModules();
    }

    @Test
    void changePassword() throws Exception {
        ChangePasswordDto dto = new ChangePasswordDto("Old123!", "New123!", "New123!");
        String authHeader = "Bearer token123";

        mockMvc.perform(
                put("/api/v1/user/password/change")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", authHeader)
                        .content(objectMapper.writeValueAsString(dto))
        ).andExpect(status().isOk());

        verify(passwordService, times(1)).changePassword(any(ChangePasswordDto.class), eq(authHeader));
    }

    @Test
    void setNewPassword() throws Exception {
        String token = "reset-token-abc";
        ResetPasswordDto body = new ResetPasswordDto("New123!", "New123!");

        mockMvc.perform(
                put("/api/v1/user/password/reset")
                        .param("token", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body))
        ).andExpect(status().isOk());

        verify(passwordService, times(1)).setNewPassword(eq(token), any(ResetPasswordDto.class));
    }
}