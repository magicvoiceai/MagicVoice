# 任务日志 - 2026-02-08 增加登出接口

## 任务描述
在 `AuthController` 中增加登出接口 `/api/auth/logout`，逻辑是清除用户 Cookie 中的 `smart_serve_token`。

## 修改内容

### 后端修改
- **文件**: `src/main/java/com/smart/serve/controller/AuthController.java`
- **操作**: 新增 `@PostMapping("/logout")` 方法。
- **逻辑**: 
    1. 使用 `ResponseCookie` 构建一个名为 `Cont.TOKEN_COOKIE_NAME` (即 `smart_serve_token`) 的 Cookie。
    2. 设置 `maxAge(0)` 使其立即过期。
    3. 设置 `path("/")` 确保覆盖全局路径下的 Cookie。
    4. 设置 `httpOnly(true)` 和 `sameSite("Lax")` 保持与登录时一致的安全属性。
    5. 返回 `200 OK` 响应，并在 Header 中包含 `Set-Cookie`。

## 验证建议
1. 登录系统，确保浏览器中存在 `smart_serve_token`。
2. 调用 `POST /api/auth/logout`。
3. 检查浏览器 Cookie，确认 `smart_serve_token` 已被移除。

## Prompt 记录
> 增加登出接口， 具体逻辑是把用户cookie 里的smart_serve_token 为key 的去掉
