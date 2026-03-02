# 任务日志：充值成功升级 VIP (2026-02-24)

## 任务目标
用户在充值成功后，要把用户的等级升级为vip。

## 变更内容

### 后端代码
- **`src/main/java/com/smart/serve/service/PaymentService.java`**:
  - 在 `processSuccessfulPayment` 方法中添加了用户等级检查和升级逻辑。
  - 逻辑：当支付成功处理时，检查 `user.getUserLevel()`。如果是 `0` (普通用户)，则将其设置为 `1` (VIP) 并更新数据库。

### 文档
- **`docs/FRONTEND_SYNC_PAYMENT.md`**:
  - 更新文档，添加关于支付成功后用户等级升级的说明，提醒前端同步更新。

### 并发控制 (补充)
- **`src/main/java/com/smart/serve/mapper/OrderMapper.java` & `src/main/resources/mapper/OrderMapper.xml`**:
  - 新增 `updateStatusIfPending` 方法，使用乐观锁 SQL (`WHERE status = 'PENDING'`) 更新订单状态。
- **`src/main/java/com/smart/serve/service/PaymentService.java`**:
  - 在 `processSuccessfulPayment` 中使用 `updateStatusIfPending` 替代原有的 `updateStatus`。
  - 检查更新影响行数，如果为 0 则直接返回，防止 Webhook 和定时任务并发执行导致重复充值。

## 验证方法
1.  **代码审查**: 确认 `PaymentService.java` 中的 `userLevel` 更新逻辑正确，且使用了 `@Transactional` 保证数据一致性。确认乐观锁逻辑正确。
2.  **功能验证**:
    -   前置条件：使用 `userLevel = 0` 的用户。
    -   操作：完成一笔支付 (模拟 Webhook 或实际支付)。
    -   预期结果：用户积分增加，且 `userLevel` 变为 `1`。日志中输出 `用户 {id} 已升级为 VIP (Level 1)`。
    -   边缘情况：如果用户已经是 VIP (Level >= 1)，支付后等级保持不变。
