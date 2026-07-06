package edu.unizg.foi.diplomski.fbudic21.finemeals.controller;

import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMLoginRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.request.FMUserRegisterRequestDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.domain.dto.response.FMLoginResponseDTO;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.AuthService;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.JWTService;
import edu.unizg.foi.diplomski.fbudic21.finemeals.service.ResetPasswordService;
import org.junit.jupiter.api.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
public class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthService authService;
    @MockitoBean
    private ResetPasswordService resetPasswordService;
    @MockitoBean
    private JWTService jwtService;

    @Test
    void register_withValidBody_returns201() throws Exception {
        FMUserRegisterRequestDTO request = new FMUserRegisterRequestDTO(
                "testname",
                "testsurname",
                "test@test.test",
                "testname",
                "test123"
        );

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        verify(authService).registerUser(any(FMUserRegisterRequestDTO.class));
    }

    @Test
    void register_withBlankFields_returns400() throws Exception {
        FMUserRegisterRequestDTO request = new FMUserRegisterRequestDTO(
                "",
                "",
                "",
                "",
                ""
        );

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON.toString())
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void login_withValidBody_returns200AndBody() throws Exception {
        FMLoginRequestDTO request = new FMLoginRequestDTO("testsurname", "test123");

        when(authService.login(any(FMLoginRequestDTO.class)))
                .thenReturn(FMLoginResponseDTO.builder().userId(1L).access("access").refresh("refresh").build());

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON.toString())
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.access").exists());
    }

    @Test
    void login_withBlankFields_returns400() throws Exception {
        FMLoginRequestDTO request = new FMLoginRequestDTO("", "");

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON.toString())
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }
}
