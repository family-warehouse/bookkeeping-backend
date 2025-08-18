# 分类管理接口文档

## 接口概览

分类管理模块负责账本分类的创建、查询、更新、删除等操作。分类用于对收入和支出进行归类管理。

**Base URL:** `/api/v1/account-books/{accountBookId}/categories`

**认证要求:** 所有接口都需要Bearer Token认证

**请求头:**

```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

## 接口列表

### 1. 获取账本分类列表

**接口地址:** `GET /api/v1/account-books/{accountBookId}/categories`

**功能描述:** 获取指定账本的所有分类

**路径参数:**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| accountBookId | UUID | 是 | 账本ID |

**查询参数:**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| type | TransactionType | 否 | 分类类型筛选 (INCOME/EXPENSE) |

**请求示例:**

```
GET /api/v1/account-books/550e8400-e29b-41d4-a716-446655440000/categories
GET /api/v1/account-books/550e8400-e29b-41d4-a716-446655440000/categories?type=EXPENSE
```

**响应示例:**

**成功响应 (200):**

```json
{
  "code": 200,
  "message": "获取分类列表成功",
  "data": [
    {
      "id": "550e8400-e29b-41d4-a716-446655440010",
      "accountBookId": "550e8400-e29b-41d4-a716-446655440000",
      "name": "餐饮",
      "type": "EXPENSE",
      "icon": "restaurant",
      "sortOrder": 1,
      "createdAt": "2024-01-15T10:30:00"
    },
    {
      "id": "550e8400-e29b-41d4-a716-446655440011",
      "accountBookId": "550e8400-e29b-41d4-a716-446655440000",
      "name": "交通",
      "type": "EXPENSE",
      "icon": "directions_car",
      "sortOrder": 2,
      "createdAt": "2024-01-15T10:30:00"
    },
    {
      "id": "550e8400-e29b-41d4-a716-446655440012",
      "accountBookId": "550e8400-e29b-41d4-a716-446655440000",
      "name": "工资",
      "type": "INCOME",
      "icon": "work",
      "sortOrder": 1,
      "createdAt": "2024-01-15T10:30:00"
    }
  ],
  "timestamp": "2024-01-15T10:30:00"
}
```

**失败响应 (403):**

```json
{
  "code": 403,
  "message": "无权限访问该账本",
  "data": null,
  "timestamp": "2024-01-15T10:30:00"
}
```

---

### 2. 创建分类

**接口地址:** `POST /api/v1/account-books/{accountBookId}/categories`

**功能描述:** 在指定账本中创建新分类

**路径参数:**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| accountBookId | UUID | 是 | 账本ID |

**请求参数:**

| 参数名 | 类型 | 必填 | 说明 | 验证规则 |
|--------|------|------|------|----------|
| name | string | 是 | 分类名称 | 不能为空，最大50个字符 |
| type | TransactionType | 是 | 分类类型 | INCOME 或 EXPENSE |
| icon | string | 否 | 分类图标 | 最大50个字符 |
| sortOrder | int | 否 | 排序顺序 | 默认为0 |

**请求示例:**

```json
{
  "name": "购物",
  "type": "EXPENSE",
  "icon": "shopping_cart",
  "sortOrder": 3
}
```

**响应示例:**

**成功响应 (200):**

```json
{
  "code": 200,
  "message": "分类创建成功",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440013",
    "accountBookId": "550e8400-e29b-41d4-a716-446655440000",
    "name": "购物",
    "type": "EXPENSE",
    "icon": "shopping_cart",
    "sortOrder": 3,
    "createdAt": "2024-01-15T11:30:00"
  },
  "timestamp": "2024-01-15T11:30:00"
}
```

**失败响应 (400):**

```json
{
  "code": 400,
  "message": "分类创建失败",
  "data": null,
  "timestamp": "2024-01-15T11:30:00"
}
```

---

### 3. 更新分类

**接口地址:** `PUT /api/v1/account-books/{accountBookId}/categories/{categoryId}`

**功能描述:** 更新分类信息

**路径参数:**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| accountBookId | UUID | 是 | 账本ID |
| categoryId | UUID | 是 | 分类ID |

**请求参数:**

| 参数名 | 类型 | 必填 | 说明 | 验证规则 |
|--------|------|------|------|----------|
| name | string | 是 | 分类名称 | 不能为空，最大50个字符 |
| type | TransactionType | 是 | 分类类型 | INCOME 或 EXPENSE |
| icon | string | 否 | 分类图标 | 最大50个字符 |
| sortOrder | int | 否 | 排序顺序 | 默认为0 |

**请求示例:**

```json
{
  "name": "网购",
  "type": "EXPENSE",
  "icon": "shopping_basket",
  "sortOrder": 4
}
```

**响应示例:**

**成功响应 (200):**

```json
{
  "code": 200,
  "message": "分类更新成功",
  "data": {
    "id": "550e8400-e29b-41d4-a716-446655440013",
    "accountBookId": "550e8400-e29b-41d4-a716-446655440000",
    "name": "网购",
    "type": "EXPENSE",
    "icon": "shopping_basket",
    "sortOrder": 4,
    "createdAt": "2024-01-15T11:30:00"
  },
  "timestamp": "2024-01-15T12:30:00"
}
```

**失败响应 (403):**

```json
{
  "code": 403,
  "message": "无权限更新该分类",
  "data": null,
  "timestamp": "2024-01-15T12:30:00"
}
```

---

### 4. 删除分类

**接口地址:** `DELETE /api/v1/account-books/{accountBookId}/categories/{categoryId}`

**功能描述:** 删除分类

**路径参数:**

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| accountBookId | UUID | 是 | 账本ID |
| categoryId | UUID | 是 | 分类ID |

**请求示例:**

```
DELETE /api/v1/account-books/550e8400-e29b-41d4-a716-446655440000/categories/550e8400-e29b-41d4-a716-446655440013
```

**响应示例:**

**成功响应 (200):**

```json
{
  "code": 200,
  "message": "分类删除成功",
  "data": "ok",
  "timestamp": "2024-01-15T12:30:00"
}
```

**失败响应 (403):**

```json
{
  "code": 403,
  "message": "无权限删除该分类",
  "data": null,
  "timestamp": "2024-01-15T12:30:00"
}
```

## 数据模型

### Category

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | UUID | 分类唯一标识 |
| accountBookId | UUID | 所属账本ID |
| name | string | 分类名称 |
| type | TransactionType | 分类类型 (INCOME/EXPENSE) |
| icon | string | 分类图标 |
| sortOrder | int | 排序顺序 |
| createdAt | LocalDateTime | 创建时间 |

### CreateCategoryRequest

| 字段名 | 类型 | 必填 | 说明 | 验证规则 |
|--------|------|------|------|----------|
| name | string | 是 | 分类名称 | 不能为空，最大50个字符 |
| type | TransactionType | 是 | 分类类型 | INCOME 或 EXPENSE |
| icon | string | 否 | 分类图标 | 最大50个字符 |
| sortOrder | int | 否 | 排序顺序 | 默认为0 |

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
| 404 | 分类不存在 |
| 500 | 服务器内部错误 |
