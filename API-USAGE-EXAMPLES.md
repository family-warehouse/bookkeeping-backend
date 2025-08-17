# API使用示例

## 完整的API调用流程

### 1. 用户注册
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "demo_user",
    "email": "demo@example.com",
    "password": "password123"
  }'
```

**响应示例：**
```json
{
  "code": 200,
  "message": "注册成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxMjM0NTY3OC05MDEyLTM0NTYtNzg5MC0xMjM0NTY3ODkwMTIiLCJ1c2VybmFtZSI6ImRlbW9fdXNlciIsImlhdCI6MTY5ODgyNTYwMCwiZXhwIjoxNjk4OTEyMDAwfQ.example_signature",
    "userId": "12345678-9012-3456-7890-123456789012",
    "username": "demo_user",
    "email": "demo@example.com"
  }
}
```

### 2. 用户登录
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "demo_user",
    "password": "password123"
  }'
```

### 3. 创建账本（使用token）
```bash
# 将上面获取的token替换到下面的命令中
export TOKEN="eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxMjM0NTY3OC05MDEyLTM0NTYtNzg5MC0xMjM0NTY3ODkwMTIiLCJ1c2VybmFtZSI6ImRlbW9fdXNlciIsImlhdCI6MTY5ODgyNTYwMCwiZXhwIjoxNjk4OTEyMDAwfQ.example_signature"

curl -X POST http://localhost:8080/api/v1/account-books \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "name": "我的家庭账本",
    "description": "记录家庭日常收支"
  }'
```

### 4. 获取账本列表
```bash
curl -X GET http://localhost:8080/api/v1/account-books \
  -H "Authorization: Bearer $TOKEN"
```

### 5. 创建分类
```bash
# 假设账本ID为 abcd1234-5678-90ef-ghij-klmnopqrstuv
export ACCOUNT_BOOK_ID="abcd1234-5678-90ef-ghij-klmnopqrstuv"

curl -X POST http://localhost:8080/api/v1/account-books/$ACCOUNT_BOOK_ID/categories \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "name": "午餐",
    "type": "EXPENSE",
    "icon": "🍽️",
    "sortOrder": 1
  }'
```

### 6. 创建交易记录
```bash
# 假设分类ID为 cdef5678-90ab-cdef-1234-567890abcdef
export CATEGORY_ID="cdef5678-90ab-cdef-1234-567890abcdef"

curl -X POST http://localhost:8080/api/v1/account-books/$ACCOUNT_BOOK_ID/transactions \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "categoryId": "'$CATEGORY_ID'",
    "amount": 25.50,
    "type": "EXPENSE",
    "description": "和同事一起吃午餐",
    "transactionDate": "2025-08-17T12:30:00"
  }'
```

## JavaScript前端示例

### React组件示例
```javascript
import React, { useState, useEffect } from 'react';
import axios from 'axios';

// 设置axios默认配置
axios.defaults.baseURL = 'http://localhost:8080';

// 请求拦截器，自动添加token
axios.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('authToken');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

function AccountBookList() {
  const [accountBooks, setAccountBooks] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchAccountBooks();
  }, []);

  const fetchAccountBooks = async () => {
    try {
      const response = await axios.get('/api/v1/account-books');
      setAccountBooks(response.data.data);
    } catch (error) {
      console.error('获取账本列表失败:', error);
      if (error.response?.status === 401) {
        // token过期或无效，跳转到登录页
        localStorage.removeItem('authToken');
        window.location.href = '/login';
      }
    } finally {
      setLoading(false);
    }
  };

  if (loading) return <div>加载中...</div>;

  return (
    <div>
      <h2>我的账本</h2>
      {accountBooks.map(book => (
        <div key={book.id}>
          <h3>{book.name}</h3>
          <p>{book.description}</p>
        </div>
      ))}
    </div>
  );
}

export default AccountBookList;
```

### 登录组件示例
```javascript
function Login() {
  const [credentials, setCredentials] = useState({
    username: '',
    password: ''
  });

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      const response = await axios.post('/api/v1/auth/login', credentials);
      const { token } = response.data.data;
      
      // 保存token到localStorage
      localStorage.setItem('authToken', token);
      
      // 跳转到主页
      window.location.href = '/dashboard';
    } catch (error) {
      console.error('登录失败:', error);
      alert('登录失败，请检查用户名和密码');
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      <input
        type="text"
        placeholder="用户名"
        value={credentials.username}
        onChange={(e) => setCredentials({...credentials, username: e.target.value})}
      />
      <input
        type="password"
        placeholder="密码"
        value={credentials.password}
        onChange={(e) => setCredentials({...credentials, password: e.target.value})}
      />
      <button type="submit">登录</button>
    </form>
  );
}
```

## 重要注意事项

1. **Token安全性**：
   - 不要在URL中传递token
   - 不要在日志中记录token
   - 使用HTTPS在生产环境中传输

2. **Token过期处理**：
   - 监听401响应，自动跳转到登录页
   - 考虑实现token刷新机制

3. **存储方式**：
   - 前端可以使用localStorage或sessionStorage存储token
   - 移动应用可以使用安全存储（Keychain/Keystore）

4. **Header格式**：
   - 必须是 `Authorization: Bearer <token>`
   - 注意"Bearer"后面有一个空格