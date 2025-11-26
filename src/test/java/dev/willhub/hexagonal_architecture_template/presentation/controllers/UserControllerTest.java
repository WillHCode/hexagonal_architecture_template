package dev.willhub.hexagonal_architecture_template.presentation.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.willhub.hexagonal_architecture_template.domain.security.Role;
import dev.willhub.hexagonal_architecture_template.persistance.entities.accounts.User;
import dev.willhub.hexagonal_architecture_template.presentation.requests.CreateUserRequest;
import dev.willhub.hexagonal_architecture_template.presentation.requests.UpdateUserRequest;
import dev.willhub.hexagonal_architecture_template.port.in.UserUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserUseCase userUseCase;

    @Autowired
    private ObjectMapper objectMapper;

    private User adminUser;
    private User regularUser;

    @BeforeEach
    void setUp() {
        adminUser = User.builder()
                .id(1)
                .email("admin@example.com")
                .password("encodedPassword")
                .role(Role.ADMIN)
                .firstName("Admin")
                .lastName("User")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        regularUser = User.builder()
                .id(2)
                .email("user@example.com")
                .password("encodedPassword")
                .role(Role.USER)
                .firstName("Regular")
                .lastName("User")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void createUser_AsAdmin_Success() throws Exception {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
                .email("newuser@example.com")
                .password("password123")
                .role(Role.USER)
                .firstName("New")
                .lastName("User")
                .build();

        when(userUseCase.createUser(anyString(), anyString(), any(Role.class), anyString(), anyString()))
                .thenReturn(regularUser);

        // When & Then
        mockMvc.perform(post("/api/v1/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.email").value("user@example.com"))
                .andExpect(jsonPath("$.role").value("USER"));

        verify(userUseCase).createUser(anyString(), anyString(), any(Role.class), anyString(), anyString());
    }

    @Test
    @WithMockUser(authorities = "USER")
    void createUser_AsUser_Forbidden() throws Exception {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
                .email("newuser@example.com")
                .password("password123")
                .role(Role.USER)
                .firstName("New")
                .lastName("User")
                .build();

        // When & Then
        mockMvc.perform(post("/api/v1/users")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());

        verify(userUseCase, never()).createUser(anyString(), anyString(), any(Role.class), anyString(), anyString());
    }

    @Test
    @WithMockUser(username = "admin@example.com", authorities = "ADMIN")
    void getUserById_AsAdmin_Success() throws Exception {
        // Given
        Integer userId = 2;
        when(userUseCase.getUserById(userId, "admin@example.com"))
                .thenReturn(Optional.of(regularUser));

        // When & Then
        mockMvc.perform(get("/api/v1/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.email").value("user@example.com"));

        verify(userUseCase).getUserById(userId, "admin@example.com");
    }

    @Test
    @WithMockUser(username = "user@example.com", authorities = "USER")
    void getUserById_AsUser_OwnProfile_Success() throws Exception {
        // Given
        Integer userId = 2;
        when(userUseCase.getUserById(userId, "user@example.com"))
                .thenReturn(Optional.of(regularUser));

        // When & Then
        mockMvc.perform(get("/api/v1/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2));

        verify(userUseCase).getUserById(userId, "user@example.com");
    }

    @Test
    @WithMockUser(username = "user@example.com", authorities = "USER")
    void getUserById_AsUser_OtherProfile_NotFound() throws Exception {
        // Given
        Integer userId = 1; // Different user
        when(userUseCase.getUserById(userId, "user@example.com"))
                .thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/v1/users/{id}", userId))
                .andExpect(status().isNotFound());

        verify(userUseCase).getUserById(userId, "user@example.com");
    }

    @Test
    @WithMockUser(username = "user@example.com")
    void getOwnProfile_Success() throws Exception {
        // Given
        when(userUseCase.getOwnProfile("user@example.com"))
                .thenReturn(Optional.of(regularUser));

        // When & Then
        mockMvc.perform(get("/api/v1/users/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("user@example.com"));

        verify(userUseCase).getOwnProfile("user@example.com");
    }

    @Test
    @WithMockUser(username = "admin@example.com", authorities = "ADMIN")
    void getUserByEmail_AsAdmin_Success() throws Exception {
        // Given
        String userEmail = "user@example.com";
        when(userUseCase.getUserByEmail(userEmail, "admin@example.com"))
                .thenReturn(Optional.of(regularUser));

        // When & Then
        mockMvc.perform(get("/api/v1/users/email/{email}", userEmail))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("user@example.com"));

        verify(userUseCase).getUserByEmail(userEmail, "admin@example.com");
    }

    @Test
    @WithMockUser(username = "user@example.com", authorities = "USER")
    void getUserByEmail_AsUser_OwnProfile_Success() throws Exception {
        // Given
        String userEmail = "user@example.com";
        when(userUseCase.getUserByEmail(userEmail, "user@example.com"))
                .thenReturn(Optional.of(regularUser));

        // When & Then
        mockMvc.perform(get("/api/v1/users/email/{email}", userEmail))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("user@example.com"));

        verify(userUseCase).getUserByEmail(userEmail, "user@example.com");
    }

    @Test
    @WithMockUser(username = "user@example.com", authorities = "USER")
    void getUserByEmail_AsUser_OtherProfile_NotFound() throws Exception {
        // Given
        String userEmail = "admin@example.com";
        when(userUseCase.getUserByEmail(userEmail, "user@example.com"))
                .thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/v1/users/email/{email}", userEmail))
                .andExpect(status().isNotFound());

        verify(userUseCase).getUserByEmail(userEmail, "user@example.com");
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void getAllUsers_AsAdmin_Success() throws Exception {
        // Given
        when(userUseCase.getAllUsers())
                .thenReturn(List.of(adminUser, regularUser));

        // When & Then
        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        verify(userUseCase).getAllUsers();
    }

    @Test
    @WithMockUser(authorities = "USER")
    void getAllUsers_AsUser_Forbidden() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isForbidden());

        verify(userUseCase, never()).getAllUsers();
    }

    @Test
    @WithMockUser(username = "admin@example.com", authorities = "ADMIN")
    void updateUser_AsAdmin_Success() throws Exception {
        // Given
        Integer userId = 2;
        UpdateUserRequest request = UpdateUserRequest.builder()
                .firstName("Updated")
                .lastName("Name")
                .build();

        User updatedUser = User.builder()
                .id(2)
                .email("user@example.com")
                .password("encodedPassword")
                .role(Role.USER)
                .firstName("Updated")
                .lastName("Name")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(userUseCase.updateUser(eq(userId), isNull(), isNull(), eq("Updated"), eq("Name"), isNull(), eq("admin@example.com")))
                .thenReturn(Optional.of(updatedUser));

        // When & Then
        mockMvc.perform(put("/api/v1/users/{id}", userId)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Updated"));

        verify(userUseCase).updateUser(eq(userId), isNull(), isNull(), eq("Updated"), eq("Name"), isNull(), eq("admin@example.com"));
    }

    @Test
    @WithMockUser(username = "user@example.com")
    void updateOwnProfile_Success() throws Exception {
        // Given
        UpdateUserRequest request = UpdateUserRequest.builder()
                .firstName("Updated")
                .lastName("Name")
                .build();

        User updatedUser = User.builder()
                .id(2)
                .email("user@example.com")
                .password("encodedPassword")
                .role(Role.USER)
                .firstName("Updated")
                .lastName("Name")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(userUseCase.updateOwnProfile(eq("user@example.com"), isNull(), isNull(), eq("Updated"), eq("Name")))
                .thenReturn(Optional.of(updatedUser));

        // When & Then
        mockMvc.perform(put("/api/v1/users/me")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Updated"));

        verify(userUseCase).updateOwnProfile(eq("user@example.com"), isNull(), isNull(), eq("Updated"), eq("Name"));
    }

    @Test
    @WithMockUser(authorities = "ADMIN")
    void deleteUser_AsAdmin_Success() throws Exception {
        // Given
        Integer userId = 2;
        when(userUseCase.deleteUser(userId)).thenReturn(true);

        // When & Then
        mockMvc.perform(delete("/api/v1/users/{id}", userId)
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(userUseCase).deleteUser(userId);
    }

    @Test
    @WithMockUser(authorities = "USER")
    void deleteUser_AsUser_Forbidden() throws Exception {
        // Given
        Integer userId = 2;

        // When & Then
        mockMvc.perform(delete("/api/v1/users/{id}", userId)
                        .with(csrf()))
                .andExpect(status().isForbidden());

        verify(userUseCase, never()).deleteUser(anyInt());
    }
}

