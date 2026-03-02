n-ui# 用户订单分页查询接口

## 1. 概述
新增了获取用户历史订单列表的接口，支持分页查询。

## 2. 接口详情

### 2.1 获取订单列表

- **URL**: `GET /api/user/orders`
- **鉴权**: 需要 Cookie 中包含 `smart_serve_token`
- **参数**:
    - `page` (int, 可选): 页码，默认 1
    - `limit` (int, 可选): 每页数量，默认 20

- **响应示例**:
```json
{
  "list": [
    {
      "id": 1,
      "userId": 101,
      "productId": 5,
      "amount": 1000, // 分 (10.00元)
      "currency": "USD",
      "status": "PAID", // PENDING, PAID, FAILED, EXPIRED
      "createdAt": "2026-02-24T10:00:00",
      "updatedAt": "2026-02-24T10:05:00",
      "creemCheckoutId": "cs_test_...",
      "creemOrderId": "ord_..."
    }
  ],
  "total": 100,
  "page": 1,
  "limit": 20
}
```

- **错误响应**:
```json
{
  "error": "用户未登录"
}
```

## 3. 前端实现建议
- 在用户个人中心或设置页面添加“订单历史”或“账单记录”入口。
- 使用分页组件展示订单列表。
- 展示字段建议包括：订单号(ID), 商品ID/名称(前端可能需要根据productId获取详情，或者后端补充productName，目前仅返回productId), 金额(需格式化), 状态(需翻译), 创建时间。
- 注意金额单位通常为最小货币单位（如分），前端展示时需除以 100。

## 4. 状态说明
- `PENDING`: 待支付
- `PAID`: 已支付
- `FAILED`: 支付失败
- `EXPIRED`: 订单超时关闭
