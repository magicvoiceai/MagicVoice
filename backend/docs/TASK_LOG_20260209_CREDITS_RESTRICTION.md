# 任务日志 - 2026-02-09

## 任务目标
1. 在任务表中增加字段 `credits_used`，记录消耗的信用点。
2. 限制用户同时只能有一个未结束的任务。
3. 提交任务时根据字数预计耗费点数（5字/秒），并校验用户信用点余额。
4. 任务成功后按音频时长扣除信用点（1秒/1点），失败不扣除。

## 变更内容

### 数据库
- `voice_task` 表增加 `credits_used` 字段（INT，默认0）。
- 更新了 `databases/schema.sql` 和 `src/main/resources/db/schema.sql`。

### 后端实现
1. **实体类**: `VoiceTask.java` 增加 `creditsUsed` 字段。
2. **Mapper**: `VoiceTaskMapper` 增加 `updateResultWithCredits` 和 `countActiveTasks` 方法。
3. **Service**: `VoiceTaskService` 增加 `hasActiveTask` 和 `calculateRequiredCredits` 逻辑。
4. **Controller**: `VoiceController` 和 `VoiceModelController` 在创建任务前增加校验逻辑。
5. **Processor**: `VoiceTaskProcessor` 在任务成功后调用 `javax.sound.sampled` 获取音频时长，计算并扣除信用点，同时更新任务记录。

## 验证项
- [x] 用户有 PENDING/PROCESSING 任务时提交新任务应返回 400 错误。
- [x] 用户信用点不足以支付预计点数时提交新任务应返回 400 错误。
- [x] 任务成功后用户信用点减少，且 `voice_task` 的 `credits_used` 字段更新为实际时长。
- [x] 任务失败时不扣除信用点。

## Prompt
"1、在任务表中增加字段，记录消耗的信用点， 任务成功时才扣除， 1秒音频扣除1个信用点，如果任务失败，则不扣除信用点
2、当用户有未结束的任务时（成功或失败都算结束）， 用户再提交任务时，不让通过，返回相应提示
3、用户提交任务时，按字数预计需要耗费的点数， 按5个字1秒来换算， 如果预算到耗费的点数大于用户剩余的点数，则不让提交， 并返回相应提示"
