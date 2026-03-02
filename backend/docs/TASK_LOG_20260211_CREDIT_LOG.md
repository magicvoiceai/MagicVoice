# 任务日志：增加信用点记录模块 (2026-02-11)

## 任务目标
增加信用点记录模块，记录用户信用点的每次变动（增加或减少）及其原因。

## 实施内容

### 1. 数据库变更
- 在 `databases/schema.sql` 中新增 `credit_log` 表。
- 字段包含：`id`, `user_id`, `change_amount`, `balance_after`, `reason`, `created_at`。

### 2. 后端开发
- **实体类**: `com.smart.serve.entity.CreditLog`。
- **持久层**: 
    - `com.smart.serve.mapper.CreditLogMapper`。
    - `src/main/resources/mapper/CreditLogMapper.xml`。
- **业务逻辑**:
    - 修改 `UserService.createUser`: 注册赠送积分时自动插入 `credit_log`。
    - 修改 `UserService.updateCredits`: 增加 `reason` 参数，在更新余额时自动插入变动记录，并加入 `@Transactional` 保证事务一致性。
    - 修改 `UserService.addCredits`: 适配带原因的更新逻辑。
    - `UserService` 增加 `getCreditLogs` 和 `getCreditLogCount` 方法支持查询。
- **任务处理**:
    - 修改 `VoiceTaskProcessor`: 任务成功扣费时，传入详细的消费原因（包含任务类型和任务 ID）。
- **API 接口**:
    - `UserController` 增加 `GET /api/user/credits/logs`: 分页查询当前用户的信用点变动历史。

## 验证建议
1. 注册新用户，检查 `credit_log` 表是否有“新用户注册赠送”记录。
2. 执行一个语音生成任务，检查任务完成后是否扣减积分，并产生“语音任务消费”记录。
3. 调用 `/api/user/credits/logs` 接口，确认能查到上述记录。

## 关联任务
- 无
