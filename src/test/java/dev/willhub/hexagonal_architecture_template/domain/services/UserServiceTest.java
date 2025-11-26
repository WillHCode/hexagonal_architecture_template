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
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UsersRepository usersRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User adminUser;
    private User moderatorUser;
    private User regularUser;
    private User clientUser;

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

        moderatorUser = User.builder()
                .id(2)
                .email("moderator@example.com")
                .password("encodedPassword")
                .role(Role.MODERATOR)
                .firstName("Moderator")
                .lastName("User")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        regularUser = User.builder()
                .id(3)
                .email("user@example.com")
                .password("encodedPassword")
                .role(Role.USER)
                .firstName("Regular")
                .lastName("User")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        clientUser = User.builder()
                .id(4)
                .email("client@example.com")
                .password("encodedPassword")
                .role(Role.CLIENT)
                .firstName("Client")
                .lastName("User")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void createUser_Success() {
        // Given
        String email = "newuser@example.com";
        String password = "password123";
        Role role = Role.USER;
        String firstName = "New";
        String lastName = "User";

        when(usersRepository.findUsersByEmail(email)).thenReturn(Optional.empty());
        when(passwordEncoder.encode(password)).thenReturn("encodedPassword");
        doNothing().when(usersRepository).save(any(User.class));

        // When
        User result = userService.createUser(email, password, role, firstName, lastName);

        // Then
        assertNotNull(result);
        assertEquals(email, result.getEmail());
        assertEquals(role, result.getRole());
        assertEquals(firstName, result.getFirstName());
        assertEquals(lastName, result.getLastName());
        verify(usersRepository).findUsersByEmail(email);
        verify(passwordEncoder).encode(password);
        verify(usersRepository).save(any(User.class));
    }

    @Test
    void createUser_UserAlreadyExists_ThrowsException() {
        // Given
        String email = "existing@example.com";
        when(usersRepository.findUsersByEmail(email)).thenReturn(Optional.of(adminUser));

        // When & Then
        assertThrows(IllegalArgumentException.class, () ->
                userService.createUser(email, "password", Role.USER, "First", "Last"));
        verify(usersRepository, never()).save(any(User.class));
    }

    @Test
    void getUserById_AdminCanAccessAnyUser() {
        // Given
        Integer userId = 3;
        String requesterEmail = "admin@example.com";

        when(usersRepository.findUsersById(userId)).thenReturn(Optional.of(regularUser));
        when(usersRepository.findUsersByEmail(requesterEmail)).thenReturn(Optional.of(adminUser));

        // When
        Optional<User> result = userService.getUserById(userId, requesterEmail);

        // Then
        assertTrue(result.isPresent());
        assertEquals(regularUser, result.get());
    }

    @Test
    void getUserById_ModeratorCanAccessAnyUser() {
        // Given
        Integer userId = 3;
        String requesterEmail = "moderator@example.com";

        when(usersRepository.findUsersById(userId)).thenReturn(Optional.of(regularUser));
        when(usersRepository.findUsersByEmail(requesterEmail)).thenReturn(Optional.of(moderatorUser));

        // When
        Optional<User> result = userService.getUserById(userId, requesterEmail);

        // Then
        assertTrue(result.isPresent());
        assertEquals(regularUser, result.get());
    }

    @Test
    void getUserById_UserCanAccessOwnProfile() {
        // Given
        Integer userId = 3;
        String requesterEmail = "user@example.com";

        when(usersRepository.findUsersById(userId)).thenReturn(Optional.of(regularUser));
        when(usersRepository.findUsersByEmail(requesterEmail)).thenReturn(Optional.of(regularUser));

        // When
        Optional<User> result = userService.getUserById(userId, requesterEmail);

        // Then
        assertTrue(result.isPresent());
        assertEquals(regularUser, result.get());
    }

    @Test
    void getUserById_UserCannotAccessOtherProfile() {
        // Given
        Integer userId = 1; // Admin user ID
        String requesterEmail = "user@example.com";

        when(usersRepository.findUsersById(userId)).thenReturn(Optional.of(adminUser));
        when(usersRepository.findUsersByEmail(requesterEmail)).thenReturn(Optional.of(regularUser));

        // When
        Optional<User> result = userService.getUserById(userId, requesterEmail);

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    void getOwnProfile_Success() {
        // Given
        String email = "user@example.com";
        when(usersRepository.findUsersByEmail(email)).thenReturn(Optional.of(regularUser));

        // When
        Optional<User> result = userService.getOwnProfile(email);

        // Then
        assertTrue(result.isPresent());
        assertEquals(regularUser, result.get());
    }

    @Test
    void getUserByEmail_AdminCanAccessAnyUser() {
        // Given
        String userEmail = "user@example.com";
        String requesterEmail = "admin@example.com";

        when(usersRepository.findUsersByEmail(userEmail)).thenReturn(Optional.of(regularUser));
        when(usersRepository.findUsersByEmail(requesterEmail)).thenReturn(Optional.of(adminUser));

        // When
        Optional<User> result = userService.getUserByEmail(userEmail, requesterEmail);

        // Then
        assertTrue(result.isPresent());
        assertEquals(regularUser, result.get());
    }

    @Test
    void getUserByEmail_UserCanAccessOwnProfile() {
        // Given
        String userEmail = "user@example.com";
        String requesterEmail = "user@example.com";

        when(usersRepository.findUsersByEmail(userEmail)).thenReturn(Optional.of(regularUser));
        when(usersRepository.findUsersByEmail(requesterEmail)).thenReturn(Optional.of(regularUser));

        // When
        Optional<User> result = userService.getUserByEmail(userEmail, requesterEmail);

        // Then
        assertTrue(result.isPresent());
        assertEquals(regularUser, result.get());
    }

    @Test
    void getUserByEmail_UserCannotAccessOtherProfile() {
        // Given
        String userEmail = "admin@example.com";
        String requesterEmail = "user@example.com";

        when(usersRepository.findUsersByEmail(userEmail)).thenReturn(Optional.of(adminUser));
        when(usersRepository.findUsersByEmail(requesterEmail)).thenReturn(Optional.of(regularUser));

        // When
        Optional<User> result = userService.getUserByEmail(userEmail, requesterEmail);

        // Then
        assertFalse(result.isPresent());
    }

    @Test
    void getAllUsers_Success() {
        // Given
        List<User> users = List.of(adminUser, moderatorUser, regularUser, clientUser);
        when(usersRepository.findAll()).thenReturn(users);

        // When
        List<User> result = userService.getAllUsers();

        // Then
        assertEquals(4, result.size());
        verify(usersRepository).findAll();
    }

    @Test
    void updateUser_AdminCanUpdateAnyUser() {
        // Given
        Integer userId = 3;
        String requesterEmail = "admin@example.com";
        String newEmail = "updated@example.com";
        String newFirstName = "Updated";

        when(usersRepository.findUsersById(userId)).thenReturn(Optional.of(regularUser));
        when(usersRepository.findUsersByEmail(requesterEmail)).thenReturn(Optional.of(adminUser));
        doNothing().when(usersRepository).save(any(User.class));

        // When
        Optional<User> result = userService.updateUser(userId, newEmail, null, newFirstName, null, null, requesterEmail);

        // Then
        assertTrue(result.isPresent());
        assertEquals(newEmail, result.get().getEmail());
        assertEquals(newFirstName, result.get().getFirstName());
        verify(usersRepository).save(any(User.class));
    }

    @Test
    void updateUser_ModeratorCanUpdateNonAdminUser() {
        // Given
        Integer userId = 3;
        String requesterEmail = "moderator@example.com";
        String newFirstName = "Updated";

        when(usersRepository.findUsersById(userId)).thenReturn(Optional.of(regularUser));
        when(usersRepository.findUsersByEmail(requesterEmail)).thenReturn(Optional.of(moderatorUser));
        doNothing().when(usersRepository).save(any(User.class));

        // When
        Optional<User> result = userService.updateUser(userId, null, null, newFirstName, null, null, requesterEmail);

        // Then
        assertTrue(result.isPresent());
        verify(usersRepository).save(any(User.class));
    }

    @Test
    void updateUser_ModeratorCannotUpdateAdmin() {
        // Given
        Integer userId = 1;
        String requesterEmail = "moderator@example.com";

        when(usersRepository.findUsersById(userId)).thenReturn(Optional.of(adminUser));
        when(usersRepository.findUsersByEmail(requesterEmail)).thenReturn(Optional.of(moderatorUser));

        // When
        Optional<User> result = userService.updateUser(userId, null, null, null, null, null, requesterEmail);

        // Then
        assertFalse(result.isPresent());
        verify(usersRepository, never()).save(any(User.class));
    }

    @Test
    void updateUser_OnlyAdminCanChangeRole() {
        // Given
        Integer userId = 3;
        String requesterEmail = "admin@example.com";
        Role newRole = Role.MODERATOR;

        when(usersRepository.findUsersById(userId)).thenReturn(Optional.of(regularUser));
        when(usersRepository.findUsersByEmail(requesterEmail)).thenReturn(Optional.of(adminUser));
        doNothing().when(usersRepository).save(any(User.class));

        // When
        Optional<User> result = userService.updateUser(userId, null, null, null, null, newRole, requesterEmail);

        // Then
        assertTrue(result.isPresent());
        assertEquals(newRole, result.get().getRole());
    }

    @Test
    void updateUser_NonAdminCannotChangeRole() {
        // Given
        Integer userId = 3;
        String requesterEmail = "moderator@example.com";
        Role newRole = Role.ADMIN;

        when(usersRepository.findUsersById(userId)).thenReturn(Optional.of(regularUser));
        when(usersRepository.findUsersByEmail(requesterEmail)).thenReturn(Optional.of(moderatorUser));
        doNothing().when(usersRepository).save(any(User.class));

        // When
        Optional<User> result = userService.updateUser(userId, null, null, null, null, newRole, requesterEmail);

        // Then
        assertTrue(result.isPresent());
        // Role should not be changed
        assertEquals(Role.USER, result.get().getRole());
    }

    @Test
    void updateOwnProfile_Success() {
        // Given
        String requesterEmail = "user@example.com";
        String newFirstName = "Updated";
        String newLastName = "Name";
        String newPassword = "newPassword123";

        when(usersRepository.findUsersByEmail(requesterEmail)).thenReturn(Optional.of(regularUser));
        when(passwordEncoder.encode(newPassword)).thenReturn("encodedNewPassword");
        doNothing().when(usersRepository).save(any(User.class));

        // When
        Optional<User> result = userService.updateOwnProfile(requesterEmail, null, newPassword, newFirstName, newLastName);

        // Then
        assertTrue(result.isPresent());
        assertEquals(newFirstName, result.get().getFirstName());
        assertEquals(newLastName, result.get().getLastName());
        verify(passwordEncoder).encode(newPassword);
        verify(usersRepository).save(any(User.class));
    }

    @Test
    void deleteUser_Success() {
        // Given
        Integer userId = 3;
        when(usersRepository.findUsersById(userId)).thenReturn(Optional.of(regularUser));
        doNothing().when(usersRepository).delete(regularUser);

        // When
        boolean result = userService.deleteUser(userId);

        // Then
        assertTrue(result);
        verify(usersRepository).delete(regularUser);
    }

    @Test
    void deleteUser_UserNotFound_ReturnsFalse() {
        // Given
        Integer userId = 999;
        when(usersRepository.findUsersById(userId)).thenReturn(Optional.empty());

        // When
        boolean result = userService.deleteUser(userId);

        // Then
        assertFalse(result);
        verify(usersRepository, never()).delete(any(User.class));
    }
}

