package dev.willhub.hexagonal_architecture_template.domain.security;

public enum Role {
    USER,
    ADMIN,
    MODERATOR,
    CLIENT;

    /**
     * Get the role from the string
     * @param role the role
     * @return the role
     */
    public static Role fromString(String role) {
        return Role.valueOf(role.toUpperCase());
    }
}
