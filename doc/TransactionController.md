# 交易管理接口文档

## 接口概览

交易管理模块负责记账交易记录的创建、查询、更新、删除等操作。交易记录包括收入和支出两种类型。

**认证要求:** 所有接口都需要Bearer Token认证

**请求头:**

```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

## 接口列表

### 1. 获取账本交易记录列表

**接口地址:** `GET /api/v1/account-books/{accountBookId}/transactions`

**功能描述:** 获取指定账本的交易记录

**路径参数:**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| accountBookId | UUID | 是 | 账本ID |

**查询参数:**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| type | TransactionType | 否 | 交易类型筛选 (INCOME/EXPENSE) |
| page | int | 否 | 页码 |
| size | int | 否 | 页大小 |

**请求示例:**

```
GET /api/v1/account-books/550e8400-e29b-41d4-a716-446655440000/transactions
GET /api/v1/account-books/550e8400-e29b-41d4-a716-446655440000/transactions?type=EXPENSE&page=0&size=20
```

**响应示例:**

**成功响应 (200):**

```json
{
  "code": 200,
  "message": "获取交易记录列表成功",
  "data": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440020",
      "accountBookId": "550e8400-e29b-41d4-a716-446655440000",
      "userId": "550e8400-e29b-41d4-a716-446655440001",
      "categoryId": "550e8400-e29b-41d4-a716-446655440010",
      "amount": 58.50,
      "type": "EXPENSE",
      "description": "午餐费用",
      "transactionDate": "2024-01-15T12:30:00",
      "createdAt": "2024-01-15T12:35:00",
      "updatedAt": "2024-01-15T12:35:00"
    },
    {
      "id": "550e8400-e29b-41d4-a716-446655440021",
      "accountBookId": "550e8400-e29b-41d4-a716-446655440000",
      "userId": "550e8400-e29b-41d4-a716-446655440001",
      "categoryId": "550e8400-e29b-41d4-a716-446655440012",
      "amount": 5000.00,
      "type": "INCOME",
      "description": "月工资",
      "transactionDate": "2024-01-01T09:00:00",
      "createdAt": "2024-01-01T09:05:00",
      "updatedAt": "2024-01-01T09:05:00"
    }
  ],
  "timestamp": "2024-01-15T13:00:00"
}
```

**失败响应 (403):**

```json
{
  "code": 403,
  "message": "无权限访问该账本",
  "data": null,
  "timestamp": "2024-01-15T13:00:00"
}
```

---

### 2. 创建交易记录

**接口地址:** `POST /api/v1/account-books/{accountBookId}/transactions`

**功能描述:** 在指定账本中创建新的交易记录

**路径参数:**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| accountBookId | UUID | 是 | 账本ID |

**请求参数:**

| 参数名 | 类型 | 必填 | 说明 | 验证规则 |
|--------|------|------|------|----------|
| categoryId | UUID | 是 | 分类ID | 不能为空 |
| amount | BigDecimal | 是 | 金额 | 不能为空，必须大于0.01 |
| type | TransactionType | 是 | 交易类型 | INCOME 或 EXPENSE |
| description | string | 否 | 交易描述 | 最大500个字符 |
| transactionDate | LocalDateTime | 是 | 交易日期时间 | 格式: yyyy-MM-dd HH:mm:ss |

**请求示例:**

```json
{
  "categoryId": "550e8400-e29b-41d4-a716-446655440010",
  "amount": 128.50,
  "type": "EXPENSE",
  "description": "晚餐聚会",
  "transactionDate": "2024-01-15 19:30:00"
}
```

**响应示例:**

**成功响应 (200):**

```json
{
  "code": 200,
  "message": "交易记录创建成功",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440022",
    "accountBookId": "550e8400-e29b-41d4-a716-446655440000",
    "userId": "550e8400-e29b-41d4-a716-446655440001",
    "categoryId": "550e8400-e29b-41d4-a716-446655440010",
    "amount": 128.50,
    "type": "EXPENSE",
    "description": "晚餐聚会",
    "transactionDate": "2024-01-15T19:30:00",
    "createdAt": "2024-01-15T20:00:00",
    "updatedAt": "2024-01-15T20:00:00"
  },
  "timestamp": "2024-01-15T20:00:00"
}
```

**失败响应 (400):**

```json
{
  "code": 400,
  "message": "交易记录创建失败",
  "data": null,
  "timestamp": "2024-01-15T20:00:00"
}
```

---

### 3. 获取交易记录详情

**接口地址:** `GET /api/v1/transactions/{id}`

**功能描述:** 根据ID获取交易记录详细信息

**路径参数:**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | UUID | 是 | 交易记录ID |

**请求示例:**

```
GET /api/v1/transactions/550e8400-e29b-41d4-a716-446655440020
```

**响应示例:**

**成功响应 (200):**

```json
{
  "code": 200,
  "message": "获取交易记录详情成功",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440020",
    "accountBookId": "550e8400-e29b-41d4-a716-446655440000",
    "userId": "550e8400-e29b-41d4-a716-446655440001",
    "categoryId": "550e8400-e29b-41d4-a716-446655440010",
    "amount": 58.50,
    "type": "EXPENSE",
    "description": "午餐费用",
    "transactionDate": "2024-01-15T12:30:00",
    "createdAt": "2024-01-15T12:35:00",
    "updatedAt": "2024-01-15T12:35:00"
  },
  "timestamp": "2024-01-15T13:00:00"
}
```

**失败响应 (403):**

```json
{
  "code": 403,
  "message": "无权限访问该交易记录",
  "data": null,
  "timestamp": "2024-01-15T13:00:00"
}
```

---

### 4. 更新交易记录

**接口地址:** `PUT /api/v1/transactions/{id}`

**功能描述:** 更新交易记录信息

**路径参数:**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | UUID | 是 | 交易记录ID |

**请求参数:**

| 参数名 | 类型 | 必填 | 说明 | 验证规则 |
|--------|------|------|------|----------|
| categoryId | UUID | 是 | 分类ID | 不能为空 |
| amount | BigDecimal | 是 | 金额 | 不能为空，必须大于0.01 |
| type | TransactionType | 是 | 交易类型 | INCOME 或 EXPENSE |
| description | string | 否 | 交易描述 | 最大500个字符 |
| transactionDate | LocalDateTime | 是 | 交易日期时间 | 格式: yyyy-MM-dd HH:mm:ss |

**请求示例:**

```json
{
  "categoryId": "550e8400-e29b-41d4-a716-446655440010",
  "amount": 68.50,
  "type": "EXPENSE",
  "description": "午餐费用（修改后）",
  "transactionDate": "2024-01-15 12:30:00"
}
```

**响应示例:**

**成功响应 (200):**

```json
{
  "code": 200,
  "message": "交易记录更新成功",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440020",
    "accountBookId": "550e8400-e29b-41d4-a716-446655440000",
    "userId": "550e8400-e29b-41d4-a716-446655440001",
    "categoryId": "550e8400-e29b-41d4-a716-446655440010",
    "amount": 68.50,
    "type": "EXPENSE",
    "description": "午餐费用（修改后）",
    "transactionDate": "2024-01-15T12:30:00",
    "createdAt": "2024-01-15T12:35:00",
    "updatedAt": "2024-01-15T14:00:00"
  },
  "timestamp": "2024-01-15T14:00:00"
}
```

**失败响应 (403):**

```json
{
  "code": 403,
  "message": "无权限更新该交易记录",
  "data": null,
  "timestamp": "2024-01-15T14:00:00"
}
```

---

### 5. 删除交易记录

**接口地址:** `DELETE /api/v1/transactions/{id}`

**功能描述:** 删除交易记录

**路径参数:**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | UUID | 是 | 交易记录ID |

**请求示例:**

```
DELETE /api/v1/transactions/550e8400-e29b-41d4-a716-446655440020
```

**响应示例:**

**成功响应 (200):**

```json
{
  "code": 200,
  "message": "交易记录删除成功",
  "data": "ok",
  "timestamp": "2024-01-15T14:30:00"
}
```

**失败响应 (403):**

```json
{
  "code": 403,
  "message": "无权限删除该交易记录",
  "data": null,
  "timestamp": "2024-01-15T14:30:00"
}
```

## 数据模型

### Transaction

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | UUID | 交易记录唯一标识 |
| accountBookId | UUID | 所属账本ID |
| userId | UUID | 用户ID |
| categoryId | UUID | 分类ID |
| amount | BigDecimal | 交易金额 |
| type | TransactionType | 交易类型 (INCOME/EXPENSE) |
| description | string | 交易描述 |
| transactionDate | LocalDateTime | 交易日期时间 |
| createdAt | LocalDateTime | 创建时间 |
| updatedAt | LocalDateTime | 更新时间 |

### CreateTransactionRequest

| 字段名 | 类型 | 必填 | 说明 | 验证规则 |
|--------|------|------|------|----------|
| categoryId | UUID | 是 | 分类ID | 不能为空 |
| amount | BigDecimal | 是 | 金额 | 不能为空，必须大于0.01 |
| type | TransactionType | 是 | 交易类型 | INCOME 或 EXPENSE |
| description | string | 否 | 交易描述 | 最大500个字符 |
| transactionDate | LocalDateTime | 是 | 交易日期时间 | 格式: yyyy-MM-dd HH:mm:ss |

### TransactionType 枚举

| 值 | 说明 |
|-----|------|
| INCOME | 收入 |
| EXPENSE | 支出 |

## 状态码说明

| 状态码 | 说明 |
|--------|------|
| 200 | 请求成功 |
| 400 | 请求参数错误 |
| 403 | 无权限操作 |
| 404 | 交易记录不存在 |
| 500 | 服务器内部错误 |

## 注意事项

1. **金额精度:** 所有金额字段使用BigDecimal类型，支持高精度计算
2. **日期格式:** transactionDate字段使用ISO 8601格式，如：2024-01-15T12:30:00
3. **分页参数:** page参数从0开始，size参数默认值由后端定义
4. **权限控制:** 用户只能操作自己有权限的账本中的交易记录
