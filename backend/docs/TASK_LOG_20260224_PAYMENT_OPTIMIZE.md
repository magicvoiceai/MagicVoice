# 任务日志：优化 Creem 接入流程与数据库同步

**日期**: 2026-02-24
**任务**: 优化接入 Creem 的流程，并生成给前端集成用的文档

## 变更内容

### 1. 数据库结构更新 (`databases/schema.sql`)
*   新增 `product` 表定义：存储 Creem 产品与系统 Credits 的映射。
*   新增 `orders` 表定义：存储支付订单状态（对应 `Order` 实体）。
*   添加了表的 `DROP` 语句，确保 schema 文件可重复执行。

### 2. 后端逻辑优化 (`src/main/java/com/smart/serve/service/PaymentService.java`)
*   **Checkout 创建优化**:
    *   移除了使用 `request_id` 传递订单 ID 的旧逻辑。
    *   改为使用 `metadata` 字段传递 `order_id` 和 `user_id`，符合 Creem 最佳实践。
*   **Webhook 处理优化**:
    *   实现了时间安全的签名验证 (`MessageDigest.isEqual`)，提高了安全性。
    *   更新了解析逻辑，优先从 `metadata.order_id` 获取本地订单 ID。
    *   增加了详细的日志记录 (`logger.info`, `logger.error`)，并使用中文输出，便于生产环境排查问题。
*   **支付状态主动查询**:
    *   新增了定时任务 `checkPendingOrders`，每 5 分钟检查一次 `PENDING` 且创建超过 5 分钟的订单。
    *   通过 Creem API 主动查询 Checkout 状态，避免因 Webhook 回调失败导致订单卡在待支付状态。
    *   重构了代码，复用了 `processSuccessfulPayment` 逻辑。

### 3. 文档生成
*   创建了 `docs/FRONTEND_SYNC_PAYMENT.md`，提供了详细的前端集成指南，包括接口调用示例和前端处理逻辑。

## 影响范围
*   后端：`PaymentService` 类及相关数据库表。
*   前端：需要按照新文档接入支付流程。
*   数据库：需要执行更新后的 SQL 脚本以创建缺失的表。

## 验证步骤
1.  执行 `databases/schema.sql` 更新数据库。
2.  调用 `POST /api/payment/checkout`，检查返回的 `checkout_url` 是否可用。
3.  模拟 Webhook 调用（需计算正确的签名），检查订单状态是否更新为 `PAID`，以及用户积分是否增加。
