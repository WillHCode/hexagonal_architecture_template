package dev.willhub.hexagonal_architecture_template.presentation.controllers;

import dev.willhub.hexagonal_architecture_template.persistance.entities.accounts.User;
import dev.willhub.hexagonal_architecture_template.presentation.requests.CreateUserRequest;
import dev.willhub.hexagonal_architecture_template.presentation.requests.UpdateUserRequest;
import dev.willhub.hexagonal_architecture_template.presentation.requests.UserResponse;
import dev.willhub.hexagonal_architecture_template.port.in.UserUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for user management
 * This is part of the hexagonal architecture - presentation layer (adapter)
 * Demonstrates RBAC (Role-Based Access Control) with @PreAuthorize annotations
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserUseCase userUseCase;

    /**
     * Create a new user - ADMIN only
     */
    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<UserResponse> createUser(@RequestBody CreateUserRequest request) {
        try {
            User user = userUseCase.createUser(
                    request.getEmail(),
                    request.getPassword(),
                    request.getRole(),
                    request.getFirstName(),
                    request.getLastName()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(mapToResponse(user));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    /**
     * Get user by ID - ADMIN and MODERATOR can access any user, USER and CLIENT can only access own profile
     * Authorization is handled in the service layer
     */
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Integer id) {
        String requesterEmail = getCurrentUserEmail();
        return userUseCase.getUserById(id, requesterEmail)
                .map(user -> ResponseEntity.ok(mapToResponse(user)))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get user by email - ADMIN and MODERATOR can access any user, USER and CLIENT can only access own profile
     * Authorization is handled in the service layer
     */
    @GetMapping("/email/{email}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserResponse> getUserByEmail(@PathVariable String email) {
        String requesterEmail = getCurrentUserEmail();
        return userUseCase.getUserByEmail(email, requesterEmail)
                .map(user -> ResponseEntity.ok(mapToResponse(user)))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get own profile - any authenticated user
     */
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserResponse> getOwnProfile() {
        String requesterEmail = getCurrentUserEmail();
        return userUseCase.getOwnProfile(requesterEmail)
                .map(user -> ResponseEntity.ok(mapToResponse(user)))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get all users - ADMIN and MODERATOR only
     */
    @GetMapping
    @PreAuthorize("hasAnyAuthority('ADMIN', 'MODERATOR')")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        List<UserResponse> users = userUseCase.getAllUsers().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    /**
     * Update user - ADMIN can update any user, MODERATOR can update non-admin users, USER and CLIENT can only update own profile
     * Authorization is handled in the service layer
     */
    @PutMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Integer id,
            @RequestBody UpdateUserRequest request) {
        String requesterEmail = getCurrentUserEmail();
        return userUseCase.updateUser(
                id,
                request.getEmail(),
                request.getPassword(),
                request.getFirstName(),
                request.getLastName(),
                request.getRole(),
                requesterEmail
        )
                .map(user -> ResponseEntity.ok(mapToResponse(user)))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Update own profile - any authenticated user
     */
    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UserResponse> updateOwnProfile(@RequestBody UpdateUserRequest request) {
        String requesterEmail = getCurrentUserEmail();
        return userUseCase.updateOwnProfile(
                requesterEmail,
                request.getEmail(),
                request.getPassword(),
                request.getFirstName(),
                request.getLastName()
        )
                .map(user -> ResponseEntity.ok(mapToResponse(user)))
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Delete user - ADMIN only
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable Integer id) {
        boolean deleted = userUseCase.deleteUser(id);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    private String getCurrentUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null ? authentication.getName() : null;
    }
}
