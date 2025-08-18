# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Development Commands

### Build and Run

```bash
# Build the application
./mvnw clean compile

# Run tests
./mvnw test

# Run the application
./mvnw spring-boot:run

# Package the application
./mvnw clean package

# Run specific test class
./mvnw test -Dtest=BookkeepingBackendApplicationTests
```

### Docker Development

```bash
# Start application with Docker Compose
docker-compose up

# Build and start
docker-compose up --build
```

## Architecture Overview

This is a **Spring Boot 3.5.3 reactive web application** using WebFlux for non-blocking, asynchronous request handling. Key architectural decisions:

### Technology Stack

- **Java 21** - Latest LTS version
- **Spring Boot WebFlux** - Reactive web framework instead of traditional Spring MVC
- **Maven** - Build tool with wrapper included
- **Lombok** - Code generation for reducing boilerplate
- **Spring Boot DevTools** - Hot reloading during development
- **Docker Compose** - Container orchestration for local development

### Project Structure

```
src/main/java/com/maeteno/bookkeeping/backend/
├── BookkeepingBackendApplication.java    # Main Spring Boot application class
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
- Tests run with `./mvnw test` or specific test classes with `-Dtest=ClassName`

## Key Configuration

- Application name: `bookkeeping-backend`
- Docker Compose currently disabled (`spring.docker.compose.enabled=false`)
- Default Spring Boot server port (8080) unless configured otherwise
- Lombok annotation processing configured in Maven compiler plugin
