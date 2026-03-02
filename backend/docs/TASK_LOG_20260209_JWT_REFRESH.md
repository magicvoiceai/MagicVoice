# 任务日志：JWT Token 自动刷新功能实现 (2026-02-09)

## 任务目标
- 在 JWT Token 中加入过期时间（24小时）。
- 当 Token 剩余有效期不足 20 分钟时，自动重新生成新 Token 并在响应中返回，以维持用户的登录状态。
- 重构 Token 生成逻辑，统一管理密钥和过期配置。

## 实施内容

### 1. 完善 JwtUtil
- 统一定义了 `JWT_SECRET` 和 `JWT_EXPIRATION` (24小时)。
- 增加了 `REFRESH_WINDOW` (20分钟) 常量。
- 实现了 `generateToken(String email, String name, Long userId)` 方法，统一 Token 生成逻辑。
- 实现了 `shouldRefresh(String token)` 方法，通过解析 Claims 中的过期时间判断是否进入刷新窗口。

### 2. 增强 LoginFilter
- 在 `LoginFilter` 中，当验证 Token 有效后，调用 `jwtUtil.shouldRefresh(token)`。
- 如果需要刷新，调用 `jwtUtil.generateToken` 生成新 Token。
- 通过 `httpResponse.addHeader(HttpHeaders.SET_COOKIE, ...)` 将新 Token 返回给前端。
- 这样实现了无感刷新：前端浏览器收到 `Set-Cookie` 指令后会自动更新本地 Cookie，下次请求将带上新 Token。

### 3. 重构 AuthController 和 GoogleAuthService
- 移除了散落在各处的硬编码 `JWT_SECRET` 和 `JWT_EXPIRATION`。
- 将原本的手动构建 Jwts 逻辑改为调用 `jwtUtil.generateToken`。
- 统一了 Claim 字段名（`userId`, `name`）。

## 验证结果
- **自动刷新**: 当 Token 快过期时，后端响应头会包含 `Set-Cookie: smart_serve_token=...`，且过期时间重置为 24 小时。
- **登录功能**: GitHub 登录、邮件验证登录、Google 登录均已适配新的 Token 生成逻辑，运行正常。

## 待办事项
- 无
