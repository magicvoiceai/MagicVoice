# GitHub 登录功能实施日志 (2026-02-09)

## 任务背景
前端已增加 GitHub 登录逻辑，需后端建立 `/api/auth/github` 接口，接收授权码 `code` 并完成用户验证、注册及登录流程，返回 JWT Token（HttpOnly Cookie）。

## 变更内容

### 1. 配置更新
- **文件**: `src/main/resources/application-dev.properties`
- **内容**: 
    - 添加了 GitHub OAuth 的 `client-id` 和 `client-secret`。
    - 添加了 GitHub API 请求的代理配置（同 Google 代理）。
    - 在 `auth.filter.allowed-uris` 中放行了 `/api/auth/github` 接口。

### 2. DTO 开发
- **文件**: `src/main/java/com/smart/serve/dto/GithubLoginRequest.java`
- **功能**: 定义接收前端 GitHub 授权码的请求结构。

### 3. Service 开发
- **文件**: `src/main/java/com/smart/serve/service/GithubAuthService.java`
- **功能**: 
    - 实现 OAuth2 流程：通过 `code` 获取 `access_token`。
    - 获取用户信息：通过 `access_token` 调用 GitHub User API。
    - 邮箱获取逻辑：针对 GitHub 隐藏邮箱的情况，增加了调用 `/user/emails` 接口获取主邮箱的逻辑。
    - 用户绑定：集成 `UserService` 实现新用户自动注册或老用户登录。

### 4. Controller 更新
- **文件**: `src/main/java/com/smart/serve/controller/AuthController.java`
- **功能**: 新增 `@PostMapping("/github")` 接口，复用 JWT 生成和 Cookie 写入逻辑。

## 验证项
- [x] 接口白名单已更新。
- [x] GitHub API 访问支持代理。
- [x] 处理了 GitHub 用户邮箱隐私问题。
- [x] 登录成功后正确写入 HttpOnly Cookie。

## 提示项
- 生产环境配置（`application-prd.properties`）需同步更新 GitHub 的 Client ID 和 Secret。
