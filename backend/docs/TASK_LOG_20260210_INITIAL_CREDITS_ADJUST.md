# 任务日志: 调整新用户初始信用点 (2026-02-10)

## 任务目标
将新用户首次登录赠送的信用点从 600 点调整为 300 点。

## 变更内容
### 后端变更
1.  **UserService.java**:
    *   修改 `DEFAULT_CREDITS` 常量值为 `300`。
    *   更新相关的 Javadoc 注释，将“默认600积分”改为“默认300积分”。
2.  **数据库脚本**:
    *   修改 `databases/schema.sql` 中 `user` 表 `credits` 字段的默认值为 `300`。
    *   修改 `src/main/resources/db/schema.sql` 中 `user` 表 `credits` 字段的默认值为 `300`。

### 文档更新
*   更新 `docs/README_TECH.md` 中的初始积分描述。
*   创建 `docs/FRONTEND_SYNC_INITIAL_CREDITS_ADJUST.md` 指引前端更新。

## 验证建议
*   注册一个新用户，检查其初始积分为 300。
*   检查数据库新记录的 `credits` 字段默认值。

## Prompt
首次登录的用户赚送信用点由600点改成300点
