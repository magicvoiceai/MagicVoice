# 任务记录：增加记录新注册用户 IP 的功能

## 任务背景
为了更好地进行风险控制和用户画像分析，需要记录新注册用户的 IP 地址。

## 变更内容

### 1. 数据库变更
- 修改 `src/main/resources/db/schema.sql`，在 `user` 表中增加 `register_ip` 字段（VARCHAR(45)）。

### 2. 后端变更
- **实体类**: `com.smart.serve.entity.User` 增加 `registerIp` 属性。
- **持久层**: `src/main/resources/mapper/UserMapper.xml` 更新 `insert` 语句和 `resultMap`，支持 `register_ip` 字段的读写。
- **服务层**: 
    - `UserService.createUser` 增加 `ip` 参数并保存到数据库。
    - `GoogleAuthService.authenticateWithGoogle` 增加 `ip` 参数并透传。
    - `GithubAuthService.authenticateWithGithub` 增加 `ip` 参数并透传。
- **控制层**: `AuthController` 增加 `getClientIp` 方法，通过 `X-Forwarded-For` 等请求头获取客户端真实 IP。在 Google、GitHub 和邮箱验证接口中，获取 IP 并传入注册逻辑。

## 验证情况
- 代码逻辑已同步更新。
- 三种注册路径（邮箱、Google、GitHub）均已覆盖。

## 任务 Prompt
增加记录新注册用户的IP 的功能
