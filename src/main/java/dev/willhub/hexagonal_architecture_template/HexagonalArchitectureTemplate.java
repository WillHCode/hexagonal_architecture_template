package dev.willhub.hexagonal_architecture_template;

import dev.willhub.hexagonal_architecture_template.domain.security.Role;
import dev.willhub.hexagonal_architecture_template.port.in.UserUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@Slf4j
@SpringBootApplication
@RequiredArgsConstructor
public class HexagonalArchitectureTemplate {

    private final UserUseCase userUseCase;

    public static void main(String[] args) {
        SpringApplication.run(HexagonalArchitectureTemplate.class, args);
    }

    /**
     * Initialize default admin user on application startup
     * This allows immediate testing of the API without manual user creation
     */
    @Bean
    CommandLineRunner initAdminUser() {
        return args -> {
            String adminEmail = "admin@example.com";
            String adminPassword = "admin123";
            
            try {
                userUseCase.createUser(
                        adminEmail,
                        adminPassword,
                        Role.ADMIN,
                        "Admin",
                        "User"
                );
                log.info("Default admin user created successfully: {}", adminEmail);
            } catch (IllegalArgumentException e) {
                log.info("Admin user already exists: {}", adminEmail);
            } catch (Exception e) {
                log.error("Error creating admin user: {}", e.getMessage());
            }
        };
    }
}
