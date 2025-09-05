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

# Run the gateway (from book-gateway module)
./mvnw spring-boot:run -pl book-gateway

# Package all modules
./mvnw clean package

# Run specific test class
./mvnw test -Dtest=BookkeepingBackendApplicationTests -pl book-app

# Build specific module
./mvnw clean compile -pl book-core
./mvnw clean compile -pl book-api
./mvnw clean compile -pl book-app
./mvnw clean compile -pl book-ai
./mvnw clean compile -pl book-gateway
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
├── book-ai/                   # Future AI functionality
│   ├── pom.xml
│   └── src/main/java/com/maeteno/bookkeeping/backend/ai/
└── book-gateway/              # Spring Cloud Gateway API网关
    ├── pom.xml
    └── src/main/java/com/maeteno/bookkeeping/backend/gateway/
        ├── GatewayApplication.java  # 网关启动类
        └── FallbackController.java  # 降级处理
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
- **网关端口**: 8080 (book-gateway模块)
- **应用端口**: 8081 (book-app模块)
- Lombok annotation processing configured in Maven compiler plugin

## 网关配置

### 路由规则 (book-gateway模块)
- `/api/**` → 后端服务 (去除`/api`前缀)
- `/actuator/**` → 后端服务健康检查
- `/**` → 其他请求直接转发

### 服务地址配置
通过配置文件管理所有服务地址，支持环境变量覆盖:

```yaml
# application.yml
gateway:
  services:
    bookkeeping:
      url: http://localhost:8081

# application-prod.yml  
gateway:
  services:
    bookkeeping:
      url: ${BOOKKEEPING_URL:http://bookkeeping-service:8080}
```

### 添加新服务示例
```yaml
gateway:
  services:
    bookkeeping:
      url: http://localhost:8081
    user-service:
      url: http://localhost:8082

spring:
  cloud:
    gateway:
      routes:
        - id: user-service-api
          uri: ${gateway.services.user-service.url}
          predicates:
            - Path=/users/**
```

## 更新日志

### 2025-09-05 - Gateway模块重构
- **问题**: 初始Gateway配置中的自定义配置属性和复杂过滤器导致路由失败
- **解决方案**: 
  - 简化路由配置，使用标准的Spring Boot配置属性
  - 移除复杂的重试和熔断器配置，确保基本路由功能正常
  - 优化配置结构，使用`gateway.services`命名空间管理服务地址
- **配置变更**:
  - `services.bookkeeping.host:port` → `gateway.services.bookkeeping.url`
  - 移除了Retry和CircuitBreaker过滤器
  - 保持了StripPrefix和CORS配置
- **验证**: 测试通过，路由功能正常工作
