package dev.willhub.hexagonal_architecture_template.presentation.requests;

import dev.willhub.hexagonal_architecture_template.domain.security.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for updating a user
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserRequest {
    private String email;
    private String password;
    private String firstName;
    private String lastName;
    private Role role;
}

