# Hexagonal Architecture Template

A Java Spring Boot template demonstrating the **Hexagonal Architecture** (also known as Ports and Adapters) pattern.
This template provides a clean, maintainable structure for building applications with clear separation of concerns.

**NOTE** : this is a template based on how I implement basic hexagonal architecture.
The main reason to use this template is to speedup all the project initial configuration, it contains an example use case.
Be aware to adapt this template to your own use case and explore the example code if you need a better understanding.

## 🏗️ Architecture Overview

This project follows the Hexagonal Architecture pattern, which organizes the application into three main layers:

- **Domain Layer** (`domain/`): Contains business logic, entities, and use case interfaces (ports)
- **Application Layer** (`domain/services/`): Implements use cases and orchestrates business logic
- **Infrastructure Layer** (`persistance/`, `presentation/`): Contains adapters for external concerns (database, REST API)

### Project Structure

```
src/main/java/dev/willhub/hexagonal_architecture_template/
├── domain/                    # Domain layer (business logic)
│   ├── config/                ## Spring configuration
│   ├── security/              ## Security components (JWT, Roles)
│   └── services/              ## Application services (use case implementations)
├── port/                      # Ports (interfaces)
│   ├── in/                    ## Inbound ports (use cases)
│   └── out/                   ## Outbound ports (repositories)
├── persistance/               # Persistence adapter
│   ├── adapters/              ## Repository implementations or controller for external worker, since the JPA already implement Repositories (in port/out)
│   └── entities/              ## JPA entities
└── presentation/              # Presentation adapter
    ├── controllers/           ## REST controllers
    └── requests/              ## DTOs (Data Transfer Objects)
```

## 🚀 Getting Started

### Prerequisites

- Java 24
- Docker and Docker Compose
- Maven

### Environment 
This project use a ```.env``` so create one that look like this : 
```.env
POSTGRES_USER=
POSTGRES_PASSWORD=
POSTGRES_DB=
JWT_SECRET=

SPRING_DATASOURCE_URL=
SPRING_DATASOURCE_USERNAME=
SPRING_DATASOURCE_PASSWORD=
SPRING_JPA_DATABASE=
SPRING_JPA_DATABASE_PLATFORM=
```

Make sure that the inputs here are the same as your ```application.properties```.

The ```.env``` is mainly used for the docker compose and the ```application.properties``` defined variables for your java application.

### Running the Application

1. **Start the application using Docker Compose:**

OPTIONAL:
First create a volume "db_data",
```bash
docker volume create db_data
```

Then you can run the code using the build tag to execute the DockerFile. Add the ```-d``` argument for detached mode.
```bash
docker compose up --build
```

This command will:
- Start a PostgreSQL database container
- Build and start the Spring Boot application container
- Set up all necessary services

2. **Access Swagger UI:**

Open your browser and navigate to:
```
http://localhost:8081/swagger-ui.html
```

### Stopping the Application

```bash
docker compose down
```

To also remove volumes (database data):

```bash
docker compose down -v
```

## 🧪 Testing with Postman

A Postman collection is provided for easy API testing:

1. **Import the collection:**
   - Open Postman
   - Click "Import"
   - Select `Hexagonal_Architecture_Template.postman_collection.json`

2. **Set up environment variables (if not already set when importing):**
   - Create a new environment in Postman
   - Add variable `baseUrl` with value `http://localhost:8081`
   - The `authToken` variable will be automatically set after authentication

3. **Test the API:**
   - First, authenticate as different roles to get JWT tokens
   - Use the "Setup-Create Test Users" folder to create test users (requires ADMIN token)
   - Test RBAC by trying different operations with different role tokens
   - The collection is organized by permission levels to demonstrate RBAC

## 🔐 Security

### Roles

The application supports the following roles:
- `USER` - Standard user with limited access (own profile only)
- `ADMIN` - Administrator with full access to all operations
- `MODERATOR` - Moderator with read access to all users and update access to non-admin users
- `CLIENT` - Client user with limited access (own profile only)

### Role-Based Access Control (RBAC)

The application implements RBAC using Spring Security's `@PreAuthorize` annotations. Here's the permission matrix:

| Operation          | ADMIN | MODERATOR | USER | CLIENT |
|--------------------|-------|-----------|------|--------|
| Create User        | ✅     | ❌         | ❌    | ❌      |
| Get All Users      | ✅     | ✅         | ❌    | ❌      |
| Get Any User       | ✅     | ✅         | ❌    | ❌      |
| Get Own Profile    | ✅     | ✅         | ✅    | ✅      |
| Update Any User    | ✅     | ✅*        | ❌    | ❌      |
| Update Own Profile | ✅     | ✅         | ✅    | ✅      |
| Delete User        | ✅     | ❌         | ❌    | ❌      |
| Change User Role   | ✅     | ❌         | ❌    | ❌      |

*MODERATOR can update non-admin users only

### JWT Authentication

- JWT tokens are valid for 24 hours
- Tokens must be included in the `Authorization` header as: `Bearer <token>`
- The authentication endpoint (`/api/v1/authenticate`) is publicly accessible
- All other endpoints require authentication
- Authorization is enforced at both the controller level (using `@PreAuthorize`) and service level (business logic validation)

### Application Profiles

The application supports multiple profiles:

- **dev**: Development profile (default)
- **prod**: Production profile

Configure the active profile in `application.properties` or via environment variables.

### Database Configuration

The application uses PostgreSQL. Database configuration is managed through:
- `application-dev.properties` - Development database settings
- `application-prod.properties` - Production database settings

Default database credentials (configured in `compose.yaml`):
- Database: `hexagonal_architecture`
- Username: `template`
- Password: `hexagonal`

## 📦 Dependencies

Key dependencies:
- **Spring Boot** - Application framework
- **Spring Security** - Security framework
- **Spring Data JPA** - Data persistence
- **PostgreSQL** - Database
- **JWT (jjwt)** - JSON Web Token support
- **Lombok** - Boilerplate code reduction
- **OpenAPI/Swagger** - API documentation
