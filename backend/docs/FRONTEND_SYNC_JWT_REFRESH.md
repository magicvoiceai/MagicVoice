# 前端同步建议：JWT Token 自动刷新

## 变更描述
后端现在实现了 JWT Token 的自动刷新逻辑。当 Token 距离过期时间不足 20 分钟时，后端会在响应头中通过 `Set-Cookie` 返回一个新的 `smart_serve_token`。

## 前端同步动作
由于我们使用的是 `HttpOnly` Cookie，浏览器会自动处理 `Set-Cookie` 响应头并更新本地 Cookie。因此，**前端代码不需要进行逻辑修改**。

## 验证方法
1. 登录系统。
2. 在浏览器开发者工具的 "Network" 面板中查看 API 请求。
3. 如果 Token 进入了刷新窗口，你会看到某个 API 请求的响应头中包含：
   `Set-Cookie: smart_serve_token=...; HttpOnly; SameSite=Lax; Path=/; Max-Age=3600`
4. 验证后续请求是否带上了新的 Cookie 值。

## 提示
- 请确保前端请求配置了 `withCredentials: true` (如果你使用的是 axios)，虽然目前看来是同源请求或已正确配置 CORS。
- 如果用户长时间不操作超过 24 小时，Token 仍会失效，此时前端应正常处理 401 错误并跳转登录。
