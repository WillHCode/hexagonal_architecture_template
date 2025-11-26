package dev.willhub.hexagonal_architecture_template.presentation.requests;

import dev.willhub.hexagonal_architecture_template.domain.security.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for user information
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private Integer id;
    private String email;
    private String firstName;
    private String lastName;
    private Role role;
    private java.time.LocalDateTime createdAt;
    private java.time.LocalDateTime updatedAt;
}

