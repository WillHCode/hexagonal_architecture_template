package dev.willhub.hexagonal_architecture_template.domain.services;

import dev.willhub.hexagonal_architecture_template.domain.security.Role;
import dev.willhub.hexagonal_architecture_template.persistance.entities.accounts.User;
import dev.willhub.hexagonal_architecture_template.port.in.UserUseCase;
import dev.willhub.hexagonal_architecture_template.port.out.UsersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service implementation for user management
 * This is part of the hexagonal architecture - domain service (application layer)
 */
@Service
@RequiredArgsConstructor
public class UserService implements UserUseCase {

    private final UsersRepository usersRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public User createUser(String email, String password, Role role, String firstName, String lastName) {
        if (usersRepository.findUsersByEmail(email).isPresent()) {
            throw new IllegalArgumentException("User with email " + email + " already exists");
        }
        User user = User.builder()
                .email(email)
                .password(passwordEncoder.encode(password))
                .role(role != null ? role : Role.USER)
                .firstName(firstName)
                .lastName(lastName)
                .build();
        usersRepository.save(user);
        return user;
    }

    @Override
    public Optional<User> getUserById(Integer id, String requesterEmail) {
        Optional<User> userOpt = usersRepository.findUsersById(id);
        return authorizeUserAccess(userOpt, requesterEmail);
    }

    @Override
    public Optional<User> getUserByEmail(String email, String requesterEmail) {
        Optional<User> userOpt = usersRepository.findUsersByEmail(email);
        return authorizeUserAccess(userOpt, requesterEmail);
    }

    @Override
    public Optional<User> getOwnProfile(String requesterEmail) {
        return usersRepository.findUsersByEmail(requesterEmail);
    }

    @Override
    public List<User> getAllUsers() {
        return usersRepository.findAll();
    }

    @Override
    public Optional<User> updateUser(Integer id, String email, String password, String firstName, String lastName, Role role, String requesterEmail) {
        Optional<User> userOpt = usersRepository.findUsersById(id);
        if (userOpt.isEmpty()) {
            return Optional.empty();
        }

        User user = userOpt.get();
        Optional<User> requesterOpt = usersRepository.findUsersByEmail(requesterEmail);
        if (requesterOpt.isEmpty()) {
            return Optional.empty();
        }

        User requester = requesterOpt.get();
        if (!canUpdateUser(requester, user)) {
            return Optional.empty();
        }

        applyUserUpdates(user, email, password, firstName, lastName);

        // Only ADMIN can change roles
        if (role != null && requester.getRole() == Role.ADMIN) {
            user.setRole(role);
        }

        usersRepository.save(user);
        return Optional.of(user);
    }

    @Override
    public Optional<User> updateOwnProfile(String requesterEmail, String email, String password, String firstName, String lastName) {
        Optional<User> userOpt = usersRepository.findUsersByEmail(requesterEmail);
        if (userOpt.isEmpty()) {
            return Optional.empty();
        }

        User user = userOpt.get();
        applyUserUpdates(user, email, password, firstName, lastName);

        usersRepository.save(user);
        return Optional.of(user);
    }

    @Override
    public boolean deleteUser(Integer id) {
        Optional<User> userOpt = usersRepository.findUsersById(id);
        if (userOpt.isPresent()) {
            usersRepository.delete(userOpt.get());
            return true;
        }
        return false;
    }

    // Private helper methods

    /**
     * Authorizes access to user data based on requester's role and relationship
     */
    private Optional<User> authorizeUserAccess(Optional<User> userOpt, String requesterEmail) {
        if (userOpt.isEmpty()) {
            return Optional.empty();
        }

        User user = userOpt.get();
        Optional<User> requesterOpt = usersRepository.findUsersByEmail(requesterEmail);
        if (requesterOpt.isEmpty()) {
            return Optional.empty();
        }

        User requester = requesterOpt.get();

        // ADMIN and MODERATOR can access any user
        if (isPrivilegedRole(requester.getRole())) {
            return userOpt;
        }

        // USER and CLIENT can only access their own profile
        if (user.getEmail().equals(requesterEmail)) {
            return userOpt;
        }

        return Optional.empty();
    }

    /**
     * Checks if requester has permission to update the target user
     */
    private boolean canUpdateUser(User requester, User targetUser) {
        if (requester.getRole() == Role.ADMIN) {
            return true;
        }

        if (requester.getRole() == Role.MODERATOR) {
            return targetUser.getRole() != Role.ADMIN;
        }

        return targetUser.getEmail().equals(requester.getEmail());
    }

    /**
     * Checks if a role has privileged access (ADMIN or MODERATOR)
     */
    private boolean isPrivilegedRole(Role role) {
        return role == Role.ADMIN || role == Role.MODERATOR;
    }

    /**
     * Applies non-null updates to user fields
     */
    private void applyUserUpdates(User user, String email, String password, String firstName, String lastName) {
        if (email != null && !email.isEmpty()) {
            user.setEmail(email);
        }
        if (password != null && !password.isEmpty()) {
            user.setPassword(passwordEncoder.encode(password));
        }
        if (firstName != null) {
            user.setFirstName(firstName);
        }
        if (lastName != null) {
            user.setLastName(lastName);
        }
    }
}