# 任务日志: 2026-02-09 - 修改新用户初始信用点

## 1. 任务背景
- **日期**: 2026-02-09
- **任务**: 修改新用户第一次登录注册时，赠送的信用点数量。
- **原状态**: 新用户注册赠送 100 信用点。
- **目标**: 新用户注册赠送 600 信用点。

## 2. 修改内容
### 后端变更
- **文件**: `src/main/java/com/smart/serve/service/UserService.java`
- **变更**: 将 `DEFAULT_CREDITS` 常量从 100 修改为 600。
- **注释更新**: 同步更新了 `createUser` 方法的 JavaDoc 注释。
- **文件**: `src/main/java/com/smart/serve/dto/LoginResponse.java`
- **变更**: 添加了 `isNewUser` 字段，用于告知前端用户是否为首次注册登录。
- **文件**: `src/main/java/com/smart/serve/service/GoogleAuthService.java`
- **变更**: 登录响应中包含 `isNewUser` 状态。
- **文件**: `src/main/java/com/smart/serve/controller/AuthController.java`
- **变更**: GitHub 和邮箱登录逻辑现在会识别并返回 `isNewUser` 状态。

## 3. 验证情况
- 修改了应用层的逻辑，确保所有通过 `getOrCreateUser` 创建的新用户都能获得 600 信用点。

## 4. Prompt 记录
> 修改： 新用户第一次登录注册时，赠送600信用点
