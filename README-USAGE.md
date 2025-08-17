# 记账后端服务使用指南

## 功能概述

✅ **已完成功能：**
- 用户认证系统（注册、登录、JWT Token）
- 账本管理（创建、查看、更新、删除）
- 分类管理（支出/收入分类）
- 交易记录管理（记录收支详情）
- 多用户账本共享支持
- 响应式API设计（WebFlux + R2DBC）
- 完整的权限控制

## 快速启动

### 1. 启动数据库
```bash
# 使用Docker Compose启动PostgreSQL
docker-compose up postgres -d
```

### 2. 创建数据库表结构
由于R2DBC不支持自动SQL初始化，需要手动执行数据库脚本：

```bash
# 连接到PostgreSQL
psql -h localhost -p 5432 -U bookkeeping -d bookkeeping

# 执行初始化脚本
\i src/main/resources/db/01-schema.sql
\i src/main/resources/db/02-data.sql
```

### 3. 启动应用
```bash
./mvnw spring-boot:run
```

应用将在 http://localhost:8080 启动

### 4. API文档
访问 Swagger UI: http://localhost:8080/swagger-ui.html

## API概览

### 认证相关
- `POST /api/v1/auth/register` - 用户注册
- `POST /api/v1/auth/login` - 用户登录  
- `POST /api/v1/auth/logout` - 用户登出

### 账本管理
- `GET /api/v1/account-books` - 获取用户账本列表
- `POST /api/v1/account-books` - 创建账本
- `GET /api/v1/account-books/{id}` - 获取账本详情
- `PUT /api/v1/account-books/{id}` - 更新账本
- `DELETE /api/v1/account-books/{id}` - 删除账本（仅所有者）

### 分类管理
- `GET /api/v1/account-books/{id}/categories` - 获取账本分类
- `POST /api/v1/account-books/{id}/categories` - 创建分类
- `PUT /api/v1/account-books/{id}/categories/{categoryId}` - 更新分类
- `DELETE /api/v1/account-books/{id}/categories/{categoryId}` - 删除分类

### 交易记录
- `GET /api/v1/account-books/{id}/transactions` - 获取交易记录
- `POST /api/v1/account-books/{id}/transactions` - 创建交易记录
- `GET /api/v1/transactions/{id}` - 获取交易详情
- `PUT /api/v1/transactions/{id}` - 更新交易记录
- `DELETE /api/v1/transactions/{id}` - 删除交易记录

## 使用示例

### 1. 注册用户
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com", 
    "password": "password123"
  }'
```

### 2. 用户登录
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "password123"
  }'
```

### 3. 创建账本（需要JWT Token）
```bash
curl -X POST http://localhost:8080/api/v1/account-books \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "name": "家庭账本",
    "description": "家庭日常收支记录"
  }'
```

## 架构特点

- **响应式编程**：使用Spring WebFlux + R2DBC实现非阻塞I/O
- **JWT认证**：无状态Token认证机制
- **权限控制**：基于用户与账本关系的细粒度权限管理
- **数据隔离**：确保用户只能访问有权限的账本数据
- **完整日志**：包含SQL查询和业务操作的详细日志

## 下一步计划

- 添加账本用户管理功能（邀请、移除用户）
- 实现统计分析API（按时间段、分类汇总）
- 添加数据导出功能（Excel、CSV）
- 实现预算管理功能
- 添加定时任务（自动备份、提醒等）