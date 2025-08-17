# 记账功能后端服务架构设计

## 项目概述

基于Spring Boot 3.5.3 + WebFlux + PostgreSQL的响应式记账后端服务

## 核心功能

1. 收入/支出记录管理
2. 自动时间戳记录
3. 多用户账本共享
4. 分类管理系统
5. 响应式API设计

## 技术栈

- **框架**: Spring Boot 3.5.3, WebFlux
- **数据库**: PostgreSQL 15+ with R2DBC
- **安全**: Spring Security + JWT
- **验证**: Bean Validation 3.0
- **测试**: JUnit 5 + Testcontainers
- **容器**: Docker + Docker Compose

## 数据库设计

### 表结构

见ER图设计，包含5个核心表：

- users: 用户信息
- account_books: 账本信息
- account_book_users: 用户-账本关联
- categories: 分类信息
- transactions: 交易记录

### 索引设计

- transactions: account_book_id, user_id, category_id, transaction_date
- categories: account_book_id, type
- account_book_users: user_id, account_book_id

## API设计规范

### 响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {...},
  "timestamp": "2024-01-01T12:00:00Z"
}
```

### 错误处理

- 400: 参数错误
- 401: 未授权
- 403: 权限不足
- 404: 资源不存在
- 500: 服务器错误

## 安全设计

- JWT Token认证
- 用户权限控制（账本级别）
- 数据隔离（账本间数据隔离）
- 输入验证和SQL注入防护

## 部署架构

- 使用Docker Compose部署
- PostgreSQL主从复制（生产环境）
- 应用水平扩展支持
- 健康检查和监控
