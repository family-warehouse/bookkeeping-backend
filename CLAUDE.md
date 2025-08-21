# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Development Commands

### Build and Run

```bash
# Build all modules
./mvnw clean compile

# Run tests for all modules
./mvnw test

# Run the application (from book-app module)
./mvnw spring-boot:run -pl book-app

# Package all modules
./mvnw clean package

# Run specific test class
./mvnw test -Dtest=BookkeepingBackendApplicationTests -pl book-app

# Build specific module
./mvnw clean compile -pl book-core
./mvnw clean compile -pl book-api
./mvnw clean compile -pl book-app
./mvnw clean compile -pl book-ai
```

### Docker Development

```bash
# Start application with Docker Compose
docker-compose up

# Build and start
docker-compose up --build
```

## Architecture Overview

This is a **multi-module Spring Boot 3.5.4 reactive web application** using WebFlux for non-blocking, asynchronous request handling. The application is organized into separate modules for better separation of concerns and maintainability.

### Technology Stack

- **Java 17** - LTS version
- **Spring Boot WebFlux** - Reactive web framework instead of traditional Spring MVC
- **Maven Multi-Module** - Build tool with wrapper included, organized in modules
- **Lombok** - Code generation for reducing boilerplate
- **Spring Boot DevTools** - Hot reloading during development
- **Docker Compose** - Container orchestration for local development

### Multi-Module Project Structure

```
bookkeeping-backend/
├── pom.xml                    # Parent POM
├── book-core/                 # Core business logic module
│   ├── pom.xml
│   └── src/main/java/com/maeteno/bookkeeping/backend/core/
│       ├── entity/           # JPA entities
│       ├── repository/       # R2DBC repositories
│       ├── service/          # Business services
│       ├── util/             # Utility classes
│       └── dto/              # Data transfer objects
├── book-api/                  # REST API controllers
│   ├── pom.xml
│   └── src/main/java/com/maeteno/bookkeeping/backend/api/
│       └── controller/       # REST controllers
├── book-app/                  # Application startup and configuration
│   ├── pom.xml
│   └── src/main/java/com/maeteno/bookkeeping/backend/app/
│       ├── BookkeepingBackendApplication.java  # Main class
│       ├── config/           # Spring configuration
│       └── security/         # Security configuration
└── book-ai/                   # Future AI functionality
    ├── pom.xml
    └── src/main/java/com/maeteno/bookkeeping/backend/ai/
```

### Reactive Architecture

- Uses **WebFlux** for reactive programming model
- Built for handling high-concurrency with non-blocking I/O
- Test framework includes **Reactor Test** for testing reactive streams
- Consider using `Mono` and `Flux` types for reactive data handling

### Development Environment

- **Spring Boot DevTools** enabled for automatic restart on code changes
- **Docker Compose** integration available but currently disabled in application.properties
- **Lombok** configured with annotation processing for compile-time code generation

### Testing Strategy

- **JUnit 5** with Spring Boot Test support
- **Reactor Test** for testing reactive components
- Context loading test verifies Spring application startup
- Tests run with `./mvnw test` for all modules or specific test classes with `-Dtest=ClassName -pl module-name`
- Module-specific testing allows for isolated testing of business logic, API, and application layers

## Key Configuration

- Application name: `bookkeeping-backend`
- Docker Compose currently disabled (`spring.docker.compose.enabled=false`)
- Default Spring Boot server port (8080) unless configured otherwise
- Lombok annotation processing configured in Maven compiler plugin
