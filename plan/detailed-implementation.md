# 记账功能后端服务详细实施指南

## 项目结构规划

```
src/main/java/com/maeteno/bookkeeping/backend/
├── config/           # 配置类
├── controller/       # REST控制器
├── dto/             # 数据传输对象
├── entity/          # 实体类
├── exception/       # 异常处理
├── repository/      # 数据访问层
├── security/        # 安全配置
├── service/         # 业务逻辑层
└── util/            # 工具类
```

## 实体类设计

### User实体

```java
@Data
@Table("users")
public class User {
    @Id
    private UUID id;
    
    @Column("username")
    private String username;
    
    @Column("email")
    private String email;
    
    @Column("password_hash")
    private String passwordHash;
    
    @Column("created_at")
    private LocalDateTime createdAt;
    
    @Column("updated_at")
    private LocalDateTime updatedAt;
}
```

### AccountBook实体

```java
@Data
@Table("account_books")
public class AccountBook {
    @Id
    private UUID id;
    
    @Column("name")
    private String name;
    
    @Column("description")
    private String description;
    
    @Column("created_at")
    private LocalDateTime createdAt;
    
    @Column("updated_at")
    private LocalDateTime updatedAt;
}
```

### Category实体

```java
@Data
@Table("categories")
public class Category {
    @Id
    private UUID id;
    
    @Column("account_book_id")
    private UUID accountBookId;
    
    @Column("name")
    private String name;
    
    @Column("type")
    private TransactionType type;
    
    @Column("icon")
    private String icon;
    
    @Column("sort_order")
    private Integer sortOrder;
    
    @Column("created_at")
    private LocalDateTime createdAt;
}
```

### Transaction实体

```java
@Data
@Table("transactions")
public class Transaction {
    @Id
    private UUID id;
    
    @Column("account_book_id")
    private UUID accountBookId;
    
    @Column("user_id")
    private UUID userId;
    
    @Column("category_id")
    private UUID categoryId;
    
    @Column("amount")
    private BigDecimal amount;
    
    @Column("type")
    private TransactionType type;
    
    @Column("description")
    private String description;
    
    @Column("transaction_date")
    private LocalDateTime transactionDate;
    
    @Column("created_at")
    private LocalDateTime createdAt;
    
    @Column("updated_at")
    private LocalDateTime updatedAt;
}
```

## API端点详细设计

### 认证相关

- POST /api/v1/auth/register - 用户注册
- POST /api/v1/auth/login - 用户登录
- POST /api/v1/auth/logout - 用户登出

### 账本管理

- GET /api/v1/account-books - 获取用户账本列表
- POST /api/v1/account-books - 创建新账本
- GET /api/v1/account-books/{id} - 获取账本详情
- PUT /api/v1/account-books/{id} - 更新账本信息
- DELETE /api/v1/account-books/{id} - 删除账本
- POST /api/v1/account-books/{id}/users - 添加用户到账本
- DELETE /api/v1/account-books/{id}/users/{userId} - 从账本移除用户

### 分类管理

- GET /api/v1/account-books/{accountBookId}/categories - 获取账本分类
- POST /api/v1/account-books/{accountBookId}/categories - 创建分类
- PUT /api/v1/categories/{id} - 更新分类
- DELETE /api/v1/categories/{id} - 删除分类

### 交易记录

- GET /api/v1/account-books/{accountBookId}/transactions - 获取交易记录
- POST /api/v1/account-books/{accountBookId}/transactions - 创建交易记录
- GET /api/v1/transactions/{id} - 获取交易详情
- PUT /api/v1/transactions/{id} - 更新交易记录
- DELETE /api/v1/transactions/{id} - 删除交易记录

## 实施步骤优先级

### 高优先级（必须完成）

1. 配置PostgreSQL连接和依赖
2. 创建实体类
3. 创建Repository层
4. 创建基础Service层
5. 创建基础Controller层

### 中优先级（重要功能）

6. 用户认证和授权
7. 账本用户关联逻辑
