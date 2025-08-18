# 认证管理接口文档

## 接口概览

认证管理模块负责用户的注册、登录、登出等认证相关功能。

**Base URL:** `/api/v1/auth`

## 接口列表

### 1. 用户注册

**接口地址:** `POST /api/v1/auth/register`

**功能描述:** 创建新用户账户

**请求参数:**

| 参数名 | 类型 | 必填 | 说明 | 验证规则 |
|--------|------|------|------|----------|
| username | string | 是 | 用户名 | 3-50个字符，不能为空 |
| email | string | 是 | 邮箱地址 | 邮箱格式，不能为空 |
| password | string | 是 | 密码 | 6-100个字符，不能为空 |

**请求示例:**

```json
{
  "username": "testuser",
  "email": "test@example.com",
  "password": "password123"
}
```

**响应示例:**

**成功响应 (200):**

```json
{
  "code": 200,
  "message": "注册成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userId": "550e8400-e29b-41d4-a716-446655440000",
    "username": "testuser",
    "email": "test@example.com"
  },
  "timestamp": "2024-01-15T10:30:00"
}
```

**失败响应 (400):**

```json
{
  "code": 400,
  "message": "注册失败",
  "data": null,
  "timestamp": "2024-01-15T10:30:00"
}
```

---

### 2. 用户登录

**接口地址:** `POST /api/v1/auth/login`

**功能描述:** 用户账户登录，成功后返回JWT令牌

**请求参数:**

| 参数名 | 类型 | 必填 | 说明 | 验证规则 |
|--------|------|------|------|----------|
| username | string | 是 | 用户名 | 不能为空 |
| password | string | 是 | 密码 | 不能为空 |

**请求示例:**

```json
{
  "username": "testuser",
  "password": "password123"
}
```

**响应示例:**

**成功响应 (200):**

```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userId": "550e8400-e29b-41d4-a716-446655440000",
    "username": "testuser",
    "email": "test@example.com"
  },
  "timestamp": "2024-01-15T10:30:00"
}
```

**失败响应 (401):**

```json
{
  "code": 401,
  "message": "登录失败",
  "data": null,
  "timestamp": "2024-01-15T10:30:00"
}
```

---

### 3. 用户登出

**接口地址:** `POST /api/v1/auth/logout`

**功能描述:** 用户登出当前会话

**认证要求:** 需要Bearer Token

**请求头:**

```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**请求参数:** 无

**响应示例:**

**成功响应 (200):**

```json
{
  "code": 200,
  "message": "登出成功",
  "data": "ok",
  "timestamp": "2024-01-15T10:30:00"
}
```

## 数据模型

### AuthResponse

| 字段名 | 类型 | 说明 |
|--------|------|------|
| token | string | JWT认证令牌 |
| userId | UUID | 用户唯一标识 |
| username | string | 用户名 |
| email | string | 邮箱地址 |

### ResponseData

| 字段名 | 类型 | 说明 |
|--------|------|------|
| code | int | 响应状态码 |
| message | string | 响应消息 |
| data | T | 响应数据 |
| timestamp | LocalDateTime | 响应时间戳 |

## 状态码说明

| 状态码 | 说明 |
|--------|------|
| 200 | 请求成功 |
| 400 | 请求参数错误 |
| 401 | 认证失败 |
| 500 | 服务器内部错误 |
