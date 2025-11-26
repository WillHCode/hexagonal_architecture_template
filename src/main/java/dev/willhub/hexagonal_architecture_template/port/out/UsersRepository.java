package dev.willhub.hexagonal_architecture_template.port.out;

import dev.willhub.hexagonal_architecture_template.persistance.entities.accounts.User;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;

public interface UsersRepository extends Repository<User, Integer>{
    void save(User person);

    Optional<User> findUsersById(Integer id);

    Optional<User> findUsersByEmail(String email);

    List<User> findAll();

    void delete(User user);
}
