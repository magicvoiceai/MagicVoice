# HttpOnly Cookie 认 Token 实现说明

## 概述

本项目实现了基于 HttpOnly Cookie 的 token 认证机制，提高了应用的安全性。

## 前端实现

### 1. 安装依赖

```bash
npm install axios
```

### 2. 核心文件

#### `src/utils/request.js`
- 创建 axios 实例，配置 `withCredentials: true` 允许携带 cookie
- 请求拦截器：在每次请求前添加 `X-Update-Token-Expiry: true` header，指示后端更新 token 有效期
- 响应拦截器：处理 401 未授权错误，自动跳转到登录页

#### `src/api/auth.js`
- 定义认证相关的 API 接口：
  - `login()` - 用户名密码登录
  - `googleLogin()` - Google 登录
  - `githubLogin()` - GitHub 登录
  - `register()` - 注册
  - `logout()` - 登出
  - `getUserInfo()` - 获取用户信息
  - `refreshToken()` - 刷新 token

#### `src/views/Login.vue`
- 修改登录逻辑，使用新的 API 接口
- 登录成功后，后端会自动将 token 保存在 HttpOnly Cookie 中
- 前端不再需要手动保存 `localStorage.setItem('token', ...)`

## 后端实现要求

### 1. Cookie 设置

在登录成功后，后端需要设置 HttpOnly Cookie：

```javascript
// 伪代码示例
res.cookie('smart_serve_token', token, {
  httpOnly: true,      // 禁止 JavaScript 访问
  maxAge: 3600000,     // 3600 秒 = 1 小时
  secure: true,        // 仅 HTTPS 传输（生产环境）
  sameSite: 'strict',  // 防止 CSRF 攻击
  path: '/'            // 全站有效
});
```

### 2. API 端点

#### POST `/api/auth/login`
用户名密码登录
- 请求体：
  ```json
  {
    "username": "user123",
    "password": "password123"
  }
  ```
- 响应：设置 Cookie 并返回用户信息

#### POST `/api/auth/google`
Google 登录
- 请求体：
  ```json
  {
    "idToken": "google_id_token"
  }
  ```
- 响应：设置 Cookie 并返回用户信息

#### POST `/api/auth/refresh`
刷新 token（更新有效期）
- 请求头：`X-Update-Token-Expiry: true`
- 响应：更新 Cookie 的 maxAge

#### GET `/api/auth/user`
获取当前用户信息
- 需要从 Cookie 中读取 token 进行验证

#### POST `/api/auth/logout`
登出
- 清除 Cookie

### 3. Token 验证

所有需要认证的 API 接口都需要：
1. 从 Cookie 中读取 `smart_serve_token`
2. 验证 token 的有效性
3. 如果 token 有效，返回请求的数据
4. 如果 token 无效或过期，返回 401 状态码

### 4. CORS 配置（重要）

**⚠️ 关键注意事项**：当前端使用 `withCredentials: true` 时，后端必须明确指定允许的源（origin），**不能使用通配符 `*`**。

如果前端和后端不在同一域名，需要配置 CORS：

```javascript
// ❌ 错误配置 - 会导致 CORS 错误
app.use(cors({
  origin: '*',              // 不能使用通配符
  credentials: true
}));

// ✅ 正确配置
app.use(cors({
  origin: 'http://localhost:3000',  // 或 'http://localhost:5173'，根据前端端口
  credentials: true                 // 允许携带 cookie
}));

// ✅ 支持多个域名
app.use(cors({
  origin: [
    'http://localhost:3000',
    'http://localhost:5173',
    'https://your-production-domain.com'
  ],
  credentials: true
}));
```

**详细配置指南**：请参考 [BACKEND_CORS_CONFIG.md](./BACKEND_CORS_CONFIG.md) 文件，其中包含：
- Node.js + Express 配置
- Spring Boot 配置
- Django 配置
- Go (Gin) 配置
- 常见问题解答

**常见错误信息**：
```
Access to XMLHttpRequest at 'http://localhost:8080/api/auth/google' from origin 'http://localhost:3000' 
has been blocked by CORS policy: Response to preflight request doesn't pass access control check: 
The value of the 'Access-Control-Allow-Origin' header in the response must not be the wildcard '*' 
when the request's credentials mode is 'include'.
```

**解决方法**：确保后端 CORS 配置中的 `origin` 设置为具体的前端域名，而不是 `*`。

## 安全优势

### 1. HttpOnly Cookie
- JavaScript 无法通过 `document.cookie` 读取
- 有效防止 XSS 攻击窃取 token

### 2. 自动携带
- 浏览器自动在请求中包含 cookie
- 无需前端手动添加 Authorization header

### 3. 动态更新有效期
- 每次用户发送请求时，后端自动更新 token 有效期
- 用户活跃时不会过期，提升用户体验

### 4. SameSite 保护
- 防止 CSRF 攻击

## 使用示例

### 登录
```javascript
import { login } from '@/api/auth'

try {
  const user = await login('username', 'password')
  console.log('登录成功', user)
  // 后端已自动设置 HttpOnly Cookie
} catch (error) {
  console.error('登录失败', error)
}
```

### 发送认证请求
```javascript
import request from '@/utils/request'

// 所有使用 request 的请求都会自动携带 cookie
// 并且每次请求都会更新 token 有效期
const data = await request({
  url: '/protected/resource',
  method: 'get'
})
```

## 注意事项

1. **生产环境必须使用 HTTPS**，确保 `secure: true` 生效
2. 后端必须正确配置 CORS，允许 credentials
3. Cookie 的 `sameSite` 属性应设置为 `'strict'` 或 `'lax'`
4. Token 有效期（3600秒）可以根据实际需求调整
5. 登出时需要后端清除 cookie

## 测试建议

1. 使用浏览器开发者工具的 Application 面板检查 Cookie
2. 验证 JavaScript 无法读取到 `smart_serve_token`
3. 测试过期行为：等待 3600 秒后，请求应返回 401
4. 测试自动刷新：在 3600 秒内持续发送请求，验证 token 不会过期