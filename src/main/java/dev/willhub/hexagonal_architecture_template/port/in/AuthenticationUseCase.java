package dev.willhub.hexagonal_architecture_template.port.in;

/**
 * Use case interface for authentication operations
 * This is part of the hexagonal architecture - port/in (inbound port)
 */
public interface AuthenticationUseCase {
    /**
     * Authenticate a user and generate a JWT token
     * @param email the user email
     * @param password the user password
     * @return the JWT token if authentication is successful
     */
    String authenticate(String email, String password);
}

