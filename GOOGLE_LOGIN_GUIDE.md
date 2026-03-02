# Google登录集成完成指南

## ✅ 已完成的工作

### 1. 后端实现（Spring Boot）

#### 已创建/修改的文件：
- **backend/pom.xml** - 添加了Google OAuth相关依赖
- **backend/src/main/java/com/smart/serve/controller/AuthController.java** - Google登录API控制器
- **backend/src/main/java/com/smart/serve/dto/GoogleLoginRequest.java** - 登录请求DTO
- **backend/src/main/java/com/smart/serve/dto/LoginResponse.java** - 登录响应DTO
- **backend/src/main/java/com/smart/serve/service/GoogleAuthService.java** - Google认证服务
- **backend/src/main/resources/application.properties** - 配置了Google Client ID

### 2. 前端实现（Vue 3）

#### 已创建/修改的文件：
- **frontend/src/views/Login.vue** - 实现了Google登录逻辑
- **frontend/src/types/google.d.ts** - Google SDK的TypeScript类型声明

## 🚀 启动和测试步骤

### 前置条件

1. **安装Maven**（如果未安装）：
```bash
sudo apt install maven
```

2. **确保Node.js和npm已安装**

### 启动服务

#### 方式1：使用项目启动脚本（推荐）
```bash
chmod +x start.sh
./start.sh all
```

#### 方式2：手动启动

**启动后端：**
```bash
cd backend
mvn clean install -DskipTests
mvn spring-boot:run
```

**启动前端（新终端）：**
```bash
cd frontend
npm install  # 首次运行需要
npm run dev
```

### 测试Google登录

1. **访问前端**：http://localhost:5173（或Vite配置的端口）

2. **进入登录页面**：点击登录按钮或访问 `/login` 路由

3. **点击Google登录按钮**：
   - 会弹出Google账户选择窗口
   - 选择你的Google账户
   - 授权应用访问你的基本信息

4. **登录成功后**：
   - 前端会收到Google ID Token
   - Token会发送到后端API进行验证
   - 后端验证成功后返回JWT Token和用户信息
   - 用户信息会保存在localStorage中
   - 自动跳转到首页

## 📝 工作流程说明

### Google登录流程

```
1. 用户点击"Google"登录按钮
   ↓
2. 前端加载Google Identity Services SDK
   ↓
3. 弹出Google账户选择窗口
   ↓
4. 用户选择账户并授权
   ↓
5. Google返回ID Token到前端
   ↓
6. 前端将ID Token发送到后端: POST /api/auth/google
   ↓
7. 后端使用Google Client ID验证Token
   ↓
8. 验证成功后，后端生成JWT Token
   ↓
9. 返回JWT和用户信息给前端
   ↓
10. 前端保存用户信息和Token到localStorage
    ↓
11. 跳转到首页，登录完成
```

### API端点

**后端API：**
- `POST http://localhost:8080/api/auth/google`
  
**请求体：**
```json
{
  "idToken": "eyJhbGciOiJSUzI1NiIsImtpZCI6..."
}
```

**响应（成功）：**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "张三",
  "email": "zhangsan@gmail.com",
  "message": "登录成功"
}
```

**响应（失败）：**
```json
{
  "error": "登录失败: 无效的Google ID Token"
}
```

## 🔧 配置说明

### 后端配置 (application.properties)

```properties
# Google OAuth Configuration
google.client-id=711784939077-kgac815c17o5cirt4jcfhrnqhlqql2d3.apps.googleusercontent.com
```

### 前端配置 (Login.vue)

```javascript
const GOOGLE_CLIENT_ID = '711784939077-kgac815c17o5cirt4jcfhrnqhlqql2d3.apps.googleusercontent.com'
const BACKEND_API_URL = 'http://localhost:8080/api/auth/google'
```

## 🌐 Google Cloud Console配置

确保你的Google OAuth应用配置正确：

### 授权来源（Authorized JavaScript origins）应包含：
- `http://localhost:5173`（开发环境）
- `http://localhost:3000`（如果使用）
- 你的生产域名（如 `https://yourdomain.com`）

### 授权重定向URI（Authorized redirect URIs）应包含：
- `http://localhost:5173`（开发环境）
- 你的生产域名

## 🔐 安全说明

### 当前实现（开发环境）：
- JWT密钥是硬编码的（用于测试）
- Token有效期为24小时
- Google Token验证在本地进行

### 生产环境建议：
1. **使用环境变量存储敏感信息**：
```bash
export GOOGLE GOOGLE_CLIENT_ID=your-client-id
export JWT_SECRET=your-super-secret-key
```

2. **使用HTTPS**：生产环境必须使用HTTPS

3. **配置CORS**：限制允许的来源域名

4. **使用数据库存储用户信息**：当前实现验证成功后直接返回token，生产环境应该将用户信息持久化到数据库

5. **实现Token刷新机制**：当前Token固定24小时有效，建议添加刷新Token功能

## 🐛 故障排除

### 问题1：Google登录弹窗未出现
**原因**：Google SDK未加载或网络问题
**解决**：
- 打开浏览器控制台检查错误信息
- 确认能够访问 `https://accounts.google.com/gsi/client`
- 检查Google Client ID是否正确

### 问题2：后端验证失败
**原因**：
- Google Client ID配置错误
- Token过期或无效
- 网络问题导致无法访问Google验证服务

**解决**：
- 检查后端日志
- 确认application.properties中的client-id正确
- 检查网络连接

### 问题3：CORS错误
**原因**：跨域请求被浏览器阻止
**解决**：
- 后端已配置 `@CrossOrigin(origins = "*")`
- 确认后端服务正在运行
- 检查端口是否正确（8080）

### 问题4：端口冲突
**原因**：8080或5173端口已被占用
**解决**：
```bash
# 查找占用端口的进程
lsof -i :8080
lsof -i :5173

# 或者修改配置文件中的端口
```

## 📚 相关资源

- [Google Identity Services文档](https://developers.google.com/identity/gsi/web)
- [Spring Boot OAuth2文档](https://docs.spring.io/spring-security/reference/servlet/oauth2/index.html)
- [Google Cloud Console](https://console.cloud.google.com/)

## 🎯 下一步建议

1. ✅ 测试Google登录功能
2. 将用户信息保存到数据库
3. 实现JWT Token验证中间件
4. 添加登出功能
5. 实现用户信息修改功能
6. 添加JWT Token刷新机制
7. 集成GitHub登录（类似实现）

## 📧 联系和支持

如有问题，请检查：
1. 浏览器控制台的错误信息
2. 后端终端的日志输出
3. 确认所有配置正确