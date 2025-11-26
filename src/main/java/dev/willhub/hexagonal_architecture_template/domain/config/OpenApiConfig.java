package dev.willhub.hexagonal_architecture_template.domain.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        servers = {
                @Server(
                        url = "http://localhost:8081",
                        description = "Local Development Server"
                )
        },
        security = {
                @SecurityRequirement(name = "bearerAuth")
        }
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "JWT Authentication. Use the /api/v1/authenticate endpoint to obtain a token."
)
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Hexagonal Architecture Template API")
                        .version("1.0")
                        .description("""
                                This is a template project demonstrating Hexagonal Architecture (Ports and Adapters) pattern in Java Spring Boot.
                                
                                ## Features
                                - **User Management**: CRUD operations for user management
                                - **Role-Based Access Control (RBAC)**: Different permissions for ADMIN, MODERATOR, USER, and CLIENT roles
                                - **JWT Authentication**: Secure token-based authentication
                                
                                ## Authentication
                                To use the API, first authenticate using the `/api/v1/authenticate` endpoint to obtain a JWT token.
                                Then include the token in the Authorization header: `Bearer <token>`
                                
                                ## Roles and Permissions
                                - **ADMIN**: Full access to all operations (create, read, update, delete users, change roles)
                                - **MODERATOR**: Read all users, update non-admin users
                                - **USER**: Read and update own profile only
                                - **CLIENT**: Read and update own profile only
                                
                                ## Default Admin User
                                On application startup, a default admin user is created:
                                - Email: `admin@example.com`
                                - Password: `admin123`
                                
                                Use this to authenticate and create additional users for testing.
                                """));
    }
}
