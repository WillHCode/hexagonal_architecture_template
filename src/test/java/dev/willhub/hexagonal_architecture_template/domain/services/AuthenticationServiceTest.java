package dev.willhub.hexagonal_architecture_template.domain.services;

import dev.willhub.hexagonal_architecture_template.domain.security.Role;
import dev.willhub.hexagonal_architecture_template.persistance.entities.accounts.User;
import dev.willhub.hexagonal_architecture_template.port.out.UsersRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private CustomUserDetails userDetailsService;

    @Mock
    private JwTService jwtService;

    @InjectMocks
    private AuthenticationService authenticationService;

    private User testUser;
    private String testToken;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1)
                .email("user@example.com")
                .password("encodedPassword")
                .role(Role.USER)
                .firstName("Test")
                .lastName("User")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        testToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.testToken";
    }

    @Test
    void authenticate_Success() {
        // Given
        String email = "user@example.com";
        String password = "password123";

        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(userDetailsService.loadUserByUsername(email)).thenReturn(testUser);
        when(jwtService.generateToken(any(UserDetails.class))).thenReturn(testToken);

        // When
        String result = authenticationService.authenticate(email, password);

        // Then
        assertNotNull(result);
        assertEquals(testToken, result);
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userDetailsService).loadUserByUsername(email);
        verify(jwtService).generateToken(testUser);
    }

    @Test
    void authenticate_InvalidCredentials_ThrowsException() {
        // Given
        String email = "user@example.com";
        String password = "wrongPassword";

        doThrow(new BadCredentialsException("Bad credentials"))
                .when(authenticationManager)
                .authenticate(any(UsernamePasswordAuthenticationToken.class));

        // When & Then
        assertThrows(BadCredentialsException.class, () ->
                authenticationService.authenticate(email, password));
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userDetailsService, never()).loadUserByUsername(anyString());
        verify(jwtService, never()).generateToken(any(UserDetails.class));
    }

    @Test
    void authenticate_UserNotFound_ThrowsException() {
        // Given
        String email = "nonexistent@example.com";
        String password = "password123";

        Authentication authentication = mock(Authentication.class);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(userDetailsService.loadUserByUsername(email))
                .thenThrow(new org.springframework.security.core.userdetails.UsernameNotFoundException("User not found"));

        // When & Then
        assertThrows(org.springframework.security.core.userdetails.UsernameNotFoundException.class, () ->
                authenticationService.authenticate(email, password));
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(userDetailsService).loadUserByUsername(email);
        verify(jwtService, never()).generateToken(any(UserDetails.class));
    }
}

