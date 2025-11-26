package dev.willhub.hexagonal_architecture_template.presentation.requests;

import dev.willhub.hexagonal_architecture_template.domain.security.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for creating a user
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateUserRequest {
    private String email;
    private String password;
    private Role role;
    private String firstName;
    private String lastName;
}

