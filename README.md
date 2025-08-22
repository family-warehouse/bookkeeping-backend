# 记账功能后端服务

基于Spring Boot 3.5.3 + WebFlux + PostgreSQL的响应式记账后端服务

## 技术栈

- **Java 21** - 最新LTS版本
- **Spring Boot 3.5.3** - 响应式Web框架
- **Spring WebFlux** - 非阻塞异步请求处理
- **Spring Data R2DBC** - 响应式数据库访问
- **PostgreSQL** - 关系型数据库
- **Spring Security + JWT** - 认证授权
- **Maven** - 构建工具
- **Docker Compose** - 容器编排

## 快速开始

### 环境要求

- Java 21+
- Maven 3.8+
- PostgreSQL 15+
- Docker & Docker Compose (可选)

### 数据库准备

1. 启动PostgreSQL服务
2. 执行数据库初始化脚本：
```bash
psql -U postgres -f plan/database-schema.sql
```

### 运行应用

```bash
# 编译项目
./mvnw clean compile

# 运行测试
./mvnw test

# 启动应用
./mvnw spring-boot:run

# 打包应用
./mvnw clean package
```

应用将在 `http://localhost:8080` 启动

## API文档

### 认证相关

#### 用户注册
```http
POST /api/v1/auth/register
Content-Type: application/json

{
  "username": "testuser",
  "email": "test@example.com",
  "password": "password123"
}
```

#### 用户登录
```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "username": "testuser",
  "password": "password123"
}
```

#### 响应格式
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userId": "550e8400-e29b-41d4-a716-446655440000",
    "username": "testuser",
    "email": "test@example.com"
  },
  "timestamp": "2024-01-01T12:00:00"
}
```

## 项目结构

```
  bookkeeping-backend/
  ├── pom.xml (父POM)
  ├── book-core/ (核心业务逻辑模块)
  │   ├── entity/ → core.entity
  │   ├── repository/ → core.repository
  │   ├── service/ → core.service
  │   ├── util/ → core.util
  │   └── dto/ → core.dto
  ├── book-api/ (REST API控制器模块)
  │   └── controller/ → api.controller
  ├── book-app/ (应用启动和配置模块)
  │   ├── BookkeepingBackendApplication.java
  │   ├── config/ → app.config
  │   └── security/ → app.security
  └── book-ai/ (未来AI功能模块)
```

## 配置说明

主要配置在 `application.properties`:

```properties
# 数据库配置
spring.r2dbc.url=r2dbc:postgresql://localhost:5432/bookkeeping
spring.r2dbc.username=bookkeeping
spring.r2dbc.password=bookkeeping

# JWT配置
jwt.secret=mySecretKey
jwt.expiration=86400000
```

## 开发指南

### 响应式编程
项目使用WebFlux进行响应式编程，数据操作返回`Mono`和`Flux`类型。

### 数据库操作
使用Spring Data R2DBC进行非阻塞数据库访问。

### 安全认证
- JWT令牌认证
- BCrypt密码加密
- 账本级别权限控制

## Docker部署

```bash
# 使用Docker Compose启动
docker-compose up

# 构建并启动
docker-compose up --build
```

## 开发工具

- **Spring Boot DevTools** - 热重载
- **Lombok** - 减少样板代码
- **Bean Validation** - 输入验证

```bash
export POSTGRES_PASSWORD=$(kubectl get secret --namespace default my-postgresql -o jsonpath="{.data.postgres-password}" | base64 -d)      
```

## 许可证

本项目采用 MIT 许可证