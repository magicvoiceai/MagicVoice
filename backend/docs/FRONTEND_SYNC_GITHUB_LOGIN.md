# 前端同步建议：GitHub 登录接口集成

## 接口说明
后端已完成 GitHub 登录逻辑。

**接口地址**: `/api/auth/github`  
**请求方式**: `POST`  
**请求体**:
```json
{
  "code": "从 GitHub 获取的授权码"
}
```

## 前端同步 Prompt

```markdown
请同步更新前端 GitHub 登录逻辑，使其与后端新接口对接：

1. **接口请求**:
   - 当用户从 GitHub 授权页面返回并拿到 `code` 后，向后端接口 `POST /api/auth/github` 发送该 `code`。
   - 请求头无需手动带 token，但需确保支持 `credentials: 'include'` 以接收并存储 HttpOnly Cookie。

2. **响应处理**:
   - 后端成功时返回 `LoginResponse`，包含 `username`、`email` 和 `credits`。
   - 请将返回的用户信息存储到全局状态（如 Redux/Pinia/Context）中。
   - 登录成功后，跳转至首页或原页面。

3. **异常处理**:
   - 若后端返回 `400 Bad Request`，请展示错误信息（例如：GitHub 认证失败或无法获取邮箱）。
   - 注意：如果用户的 GitHub 邮箱未验证或未绑定，后端可能会报错。

4. **字段参考**:
   LoginResponse 结构：
   {
     "token": "JWT_TOKEN_STRING", // 虽然主要通过 Cookie 验证，但前端可根据需要存储此字段
     "username": "GitHub 用户名",
     "email": "GitHub 邮箱",
     "message": "登录成功",
     "credits": 100 // 当前积分
   }
```
