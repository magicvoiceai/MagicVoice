# 任务日志：增加用户层级与 VIP 充值功能 (2026-02-15)

## 任务背景
为了实现用户分层级管理，需要引入 VIP 用户机制。
新注册用户默认为普通用户 (Level 0)，用户充值任意金额后，自动升级为 VIP 用户 (Level 1)。
一次充值，永久 VIP。

## 修改内容

### 1. 数据库变更
- `databases/schema.sql`:
    - 在 `user` 表中新增 `user_level` 字段 (INT)，默认值为 0。
    - 注释：`User Level: 0=Normal, 1=VIP`。

### 2. 后端代码变更

#### 实体类 (Entity)
- `src/main/java/com/smart/serve/entity/User.java`:
    - 新增 `private Integer userLevel` 字段。
    - 新增对应的 Getter 和 Setter。
    - 构造函数初始化 `userLevel` 为 0。

#### DTO
- `src/main/java/com/smart/serve/dto/LoginResponse.java`:
    - 新增 `userLevel` 字段。
    - 更新构造函数，支持传入 `userLevel`。

#### Mapper
- `src/main/java/com/smart/serve/mapper/UserMapper.java`:
    - 新增 `updateUserLevel(Long id, Integer userLevel)` 方法。
- `src/main/resources/mapper/UserMapper.xml`:
    - 更新 `UserResultMap`，添加 `user_level` 映射。
    - 更新 `findByEmail`, `findById` 查询语句，包含 `user_level`。
    - 更新 `insert` 语句，插入 `user_level`。
    - 实现 `updateUserLevel` SQL 语句。

#### Service
- `src/main/java/com/smart/serve/service/UserService.java`:
    - 新增 `recharge(Long userId, int amount)` 方法。
    - 逻辑：充值时增加积分，如果用户当前等级为 0，则升级为 1 (VIP)。

#### Controller
- `src/main/java/com/smart/serve/controller/UserController.java`:
    - 新增 `POST /api/user/recharge` 接口。
    - 参数：`{"amount": 100}`。
    - 返回：充值成功消息、最新积分、最新用户等级。
- `src/main/java/com/smart/serve/controller/AuthController.java`:
    - 更新 `githubLogin` 和 `verifyEmailLoginToken` 方法，在 `LoginResponse` 中返回 `userLevel`。
- `src/main/java/com/smart/serve/service/GoogleAuthService.java`:
    - 更新 `authenticateWithGoogle` 方法，在 `LoginResponse` 中返回 `userLevel`。

## 前端同步建议
前端需要根据 `LoginResponse` 返回的 `userLevel` 字段来显示用户身份（普通用户/VIP）。
调用充值接口后，应更新本地存储的用户信息。
详细请参考 `docs/FRONTEND_SYNC_USER_LEVEL.md` (需创建)。
