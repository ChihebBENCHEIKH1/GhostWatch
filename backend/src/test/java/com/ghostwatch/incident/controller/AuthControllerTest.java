package com.ghostwatch.incident.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ghostwatch.incident.config.JwtService;
import com.ghostwatch.incident.dto.AuthRequest;
import com.ghostwatch.incident.dto.AuthResponse;
import com.ghostwatch.incident.dto.RegisterRequest;
import com.ghostwatch.incident.service.AuthService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.bean.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockBean private AuthService authService;
    @MockBean private JwtService jwtService;
    @MockBean private UserDetailsService userDetailsService;

    @Test
    @DisplayName("POST /api/auth/register — 200 with tokens")
    void registerSuccess() throws Exception {
        var request = new RegisterRequest();
        request.setFullName("New User");
        request.setEmail("new@ghostwatch.io");
        request.setPassword("password123");

        var response = AuthResponse.builder()
                .accessToken("jwt_access")
                .refreshToken("jwt_refresh")
                .email("new@ghostwatch.io")
                .fullName("New User")
                .role("ENGINEER")
                .build();

        when(authService.register(any())).thenReturn(response);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("jwt_access"))
                .andExpect(jsonPath("$.role").value("ENGINEER"));
    }

    @Test
    @DisplayName("POST /api/auth/login — 200 with tokens")
    void loginSuccess() throws Exception {
        var request = new AuthRequest();
        request.setEmail("user@ghostwatch.io");
        request.setPassword("password123");

        var response = AuthResponse.builder()
                .accessToken("jwt_access")
                .refreshToken("jwt_refresh")
                .email("user@ghostwatch.io")
                .fullName("Test User")
                .role("ENGINEER")
                .build();

        when(authService.authenticate(any())).thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("jwt_access"))
                .andExpect(jsonPath("$.fullName").value("Test User"));
    }

    @Test
    @DisplayName("POST /api/auth/register — 400 on invalid email")
    void registerValidationFails() throws Exception {
        var request = new RegisterRequest();
        request.setFullName("User");
        request.setEmail("not-an-email");
        request.setPassword("password123");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
