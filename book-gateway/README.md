# Gateway Module - 网关模块

Spring Cloud Gateway模块，提供API网关功能。

## 功能特点

- **纯配置文件驱动**: 所有路由配置都在配置文件中，无硬编码
- **环境变量支持**: 支持通过环境变量配置服务地址
- **多环境配置**: 提供dev、prod等环境配置文件
- **重试机制**: API请求自动重试功能
- **CORS支持**: 跨域请求支持
- **健康检查**: 独立的健康检查路由
- **降级处理**: 服务不可用时的降级响应

## 路由配置

### 当前路由规则

1. **API路由** (`/api/**`) → 后端服务 (去除`/api`前缀)
2. **健康检查** (`/actuator/**`) → 后端服务健康检查端点
3. **默认路由** (`/**`) → 后端服务的其他请求

### 服务配置

```yaml
services:
  bookkeeping:
    host: localhost
    port: 8081
  # 新服务示例:
  # user-service:
  #   host: localhost
  #   port: 8082
```

## 添加新服务

1. 在配置文件中添加服务配置:
```yaml
services:
  new-service:
    host: localhost
    port: 8083
```

2. 添加路由规则:
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: new-service-api
          uri: http://${services.new-service.host}:${services.new-service.port}
          predicates:
            - Path=/new-service/**
          filters:
            - StripPrefix=1
```

## 启动方式

```bash
# 开发环境
./mvnw spring-boot:run -pl book-gateway -Dspring-boot.run.profiles=dev

# 生产环境
./mvnw spring-boot:run -pl book-gateway -Dspring-boot.run.profiles=prod
```

## 环境变量支持

生产环境可通过环境变量覆盖配置:

```bash
export BOOKKEEPING_HOST=production-server
export BOOKKEEPING_PORT=8080
```

## 监控端点

- `/actuator/health` - 健康检查
- `/actuator/gateway/routes` - 查看当前路由配置
- `/actuator/info` - 应用信息