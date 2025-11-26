package dev.willhub.hexagonal_architecture_template.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.willhub.hexagonal_architecture_template.domain.security.Role;
import dev.willhub.hexagonal_architecture_template.persistance.entities.accounts.User;
import dev.willhub.hexagonal_architecture_template.presentation.requests.AuthenticationRequest;
import dev.willhub.hexagonal_architecture_template.presentation.requests.CreateUserRequest;
import dev.willhub.hexagonal_architecture_template.presentation.requests.UpdateUserRequest;
import dev.willhub.hexagonal_architecture_template.port.out.UsersRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class UserIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UsersRepository usersRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String adminToken;
    private User adminUser;

    @BeforeEach
    void setUp() throws Exception {
        // Clean up
        usersRepository.findAll().forEach(usersRepository::delete);

        // Create admin user
        adminUser = User.builder()
                .email("admin@example.com")
                .password(passwordEncoder.encode("admin123"))
                .role(Role.ADMIN)
                .firstName("Admin")
                .lastName("User")
                .build();
        usersRepository.save(adminUser);

        // Authenticate as admin
        AuthenticationRequest authRequest = AuthenticationRequest.builder()
                .email("admin@example.com")
                .password("admin123")
                .build();

        String response = mockMvc.perform(post("/api/v1/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        adminToken = objectMapper.readTree(response).get("token").asText();
    }

    @Test
    void createUser_AsAdmin_Success() throws Exception {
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
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("newuser@example.com"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.firstName").value("New"))
                .andExpect(jsonPath("$.lastName").value("User"));
    }

    @Test
    void authenticate_AndGetOwnProfile_Success() throws Exception {
        // Given
        AuthenticationRequest authRequest = AuthenticationRequest.builder()
                .email("admin@example.com")
                .password("admin123")
                .build();

        // Authenticate
        String response = mockMvc.perform(post("/api/v1/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(authRequest)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        String token = objectMapper.readTree(response).get("token").asText();

        // Get own profile
        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("admin@example.com"))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void updateOwnProfile_Success() throws Exception {
        // Given
        UpdateUserRequest request = UpdateUserRequest.builder()
                .firstName("Updated")
                .lastName("Name")
                .build();

        // When & Then
        mockMvc.perform(put("/api/v1/users/me")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Updated"))
                .andExpect(jsonPath("$.lastName").value("Name"));
    }

    @Test
    void getAllUsers_AsAdmin_Success() throws Exception {
        // Given - Create additional users
        User user1 = User.builder()
                .email("user1@example.com")
                .password(passwordEncoder.encode("password"))
                .role(Role.USER)
                .firstName("User")
                .lastName("One")
                .build();
        usersRepository.save(user1);

        // When & Then
        mockMvc.perform(get("/api/v1/users")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2)); // admin + user1
    }

    @Test
    void createUser_DuplicateEmail_ReturnsBadRequest() throws Exception {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
                .email("admin@example.com") // Already exists
                .password("password123")
                .role(Role.USER)
                .firstName("New")
                .lastName("User")
                .build();

        // When & Then
        mockMvc.perform(post("/api/v1/users")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void accessProtectedEndpoint_WithoutToken_ReturnsUnauthorized() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/users/me"))
                .andExpect(status().isUnauthorized());
    }
}

