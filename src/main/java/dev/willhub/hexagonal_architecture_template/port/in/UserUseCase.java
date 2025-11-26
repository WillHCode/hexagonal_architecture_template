package dev.willhub.hexagonal_architecture_template.port.in;

import dev.willhub.hexagonal_architecture_template.persistance.entities.accounts.User;

import java.util.List;
import java.util.Optional;

/**
 * Use case interface for user management operations
 * This is part of the hexagonal architecture - port/in (inbound port)
 */
public interface UserUseCase {
    /**
     * Create a new user (ADMIN only)
     * @param email the user email
     * @param password the user password (will be hashed)
     * @param role the user role
     * @param firstName the user first name
     * @param lastName the user last name
     * @return the created user
     */
    User createUser(String email, String password, dev.willhub.hexagonal_architecture_template.domain.security.Role role, String firstName, String lastName);

    /**
     * Get a user by ID (ADMIN, MODERATOR can access any user; USER, CLIENT can only access own profile)
     * @param id the user ID
     * @param requesterEmail the email of the user making the request
     * @return the user if found and authorized
     */
    Optional<User> getUserById(Integer id, String requesterEmail);

    /**
     * Get a user by email (ADMIN, MODERATOR can access any user; USER, CLIENT can only access own profile)
     * @param email the user email
     * @param requesterEmail the email of the user making the request
     * @return the user if found and authorized
     */
    Optional<User> getUserByEmail(String email, String requesterEmail);

    /**
     * Get own profile (any authenticated user)
     * @param requesterEmail the email of the user making the request
     * @return the user profile
     */
    Optional<User> getOwnProfile(String requesterEmail);

    /**
     * Get all users (ADMIN, MODERATOR only)
     * @return list of all users
     */
    List<User> getAllUsers();

    /**
     * Update a user (ADMIN can update any user; MODERATOR can update non-admin users; USER, CLIENT can only update own profile)
     * @param id the user ID
     * @param email the new email (optional)
     * @param password the new password (optional, will be hashed)
     * @param firstName the new first name (optional)
     * @param lastName the new last name (optional)
     * @param role the new role (optional, ADMIN only)
     * @param requesterEmail the email of the user making the request
     * @return the updated user if found and authorized
     */
    Optional<User> updateUser(Integer id, String email, String password, String firstName, String lastName, dev.willhub.hexagonal_architecture_template.domain.security.Role role, String requesterEmail);

    /**
     * Update own profile (any authenticated user)
     * @param requesterEmail the email of the user making the request
     * @param email the new email (optional)
     * @param password the new password (optional, will be hashed)
     * @param firstName the new first name (optional)
     * @param lastName the new last name (optional)
     * @return the updated user if found
     */
    Optional<User> updateOwnProfile(String requesterEmail, String email, String password, String firstName, String lastName);

    /**
     * Delete a user (ADMIN only)
     * @param id the user ID
     * @return true if the user was deleted, false otherwise
     */
    boolean deleteUser(Integer id);
}

