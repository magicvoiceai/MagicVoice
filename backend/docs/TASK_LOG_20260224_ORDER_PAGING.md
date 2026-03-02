# 用户订单分页查询任务日志

**日期**: 2026-02-24
**作者**: Cline (AI)
**任务**: 增加用户订单的分页查询的相关接口

## 1. 任务概述
为了允许用户在前端查看其历史订单记录，后端需要提供一个支持分页的查询接口。该接口应仅返回当前登录用户的订单。

## 2. 修改内容

### 2.1 OrderMapper
- **文件**: `src/main/java/com/smart/serve/mapper/OrderMapper.java`
- **变更**:
    - 添加 `List<Order> findByUserIdWithPaging(@Param("userId") Long userId, @Param("offset") int offset, @Param("limit") int limit);`
    - 添加 `int countByUserId(@Param("userId") Long userId);`

- **文件**: `src/main/resources/mapper/OrderMapper.xml`
- **变更**:
    - 实现 `findByUserIdWithPaging`: `SELECT * FROM orders WHERE user_id = #{userId} ORDER BY created_at DESC LIMIT #{limit} OFFSET #{offset}`
    - 实现 `countByUserId`: `SELECT COUNT(*) FROM orders WHERE user_id = #{userId}`

### 2.2 UserService
- **文件**: `src/main/java/com/smart/serve/service/UserService.java`
- **变更**:
    - 注入 `OrderMapper`。
    - 添加 `getUserOrders(Long userId, int page, int limit)` 方法，处理 offset 计算。
    - 添加 `getUserOrderCount(Long userId)` 方法。

### 2.3 UserController
- **文件**: `src/main/java/com/smart/serve/controller/UserController.java`
- **变更**:
    - 添加 `GET /api/user/orders` 接口。
    - 接收 `page` (默认1) 和 `limit` (默认20)。
    - 返回 `{list: [], total: 100, page: 1, limit: 20}`。

## 3. 验证计划
- 确保只有登录用户可以访问。
- 确保返回的订单属于该用户。
- 确保分页参数生效。
- 确保 total 字段正确。

## 4. 后续工作
- 前端对接该接口并在用户个人中心展示订单列表。
