package dev.willhub.hexagonal_architecture_template.presentation.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.willhub.hexagonal_architecture_template.presentation.requests.AuthenticationRequest;
import dev.willhub.hexagonal_architecture_template.port.in.AuthenticationUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthenticationController.class)
class AuthenticationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthenticationUseCase authenticationUseCase;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void authenticate_Success() throws Exception {
        // Given
        AuthenticationRequest request = AuthenticationRequest.builder()
                .email("user@example.com")
                .password("password123")
                .build();

        String token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.testToken";
        when(authenticationUseCase.authenticate("user@example.com", "password123"))
                .thenReturn(token);

        // When & Then
        mockMvc.perform(post("/api/v1/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value(token));

        verify(authenticationUseCase).authenticate("user@example.com", "password123");
    }

    @Test
    void authenticate_InvalidCredentials_ReturnsError() throws Exception {
        // Given
        AuthenticationRequest request = AuthenticationRequest.builder()
                .email("user@example.com")
                .password("wrongPassword")
                .build();

        when(authenticationUseCase.authenticate(anyString(), anyString()))
                .thenThrow(new org.springframework.security.authentication.BadCredentialsException("Bad credentials"));

        // When & Then
        mockMvc.perform(post("/api/v1/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void authenticate_MissingFields_ReturnsBadRequest() throws Exception {
        // Given
        AuthenticationRequest request = AuthenticationRequest.builder()
                .email("user@example.com")
                .build(); // Missing password

        // When & Then
        mockMvc.perform(post("/api/v1/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}

