# 前端集成文档：Creem 支付流程

本文档描述了如何在前端集成 Creem 支付功能，包括创建支付会话、跳转支付页面以及支付成功后的处理。

## 1. 支付流程概览

1.  用户在前端选择充值套餐（Product）。
2.  前端调用后端 `/api/payment/checkout` 接口。
3.  后端创建 Creem Checkout Session，返回支付链接 (`checkout_url`)。
4.  前端将用户重定向到 `checkout_url`。
5.  用户在 Creem 页面完成支付。
6.  Creem 将用户重定向回 `successUrl`（前端页面）。
7.  Creem 异步通知后端 Webhook，后端确认支付并充值积分。

## 2. API 接口说明

### 创建支付会话 (Create Checkout Session)

**接口地址**: `POST /api/payment/checkout`

**请求头**:
*   `Authorization`: `Bearer <token>` (需要登录)

**请求参数 (JSON)**:

| 字段名 | 类型 | 必填 | 说明 |
| :--- | :--- | :--- | :--- |
| `productId` | string | 是 | Creem 产品 ID (例如 `prod_xxxxx`) |
| `successUrl` | string | 是 | 支付成功后跳转的前端页面 URL |

**示例请求**:

```json
{
  "productId": "prod_12345678",
  "successUrl": "https://your-app.com/payment/success"
}
```

**响应参数 (JSON)**:

| 字段名 | 类型 | 说明 |
| :--- | :--- | :--- |
| `checkout_url` | string | Creem 支付页面 URL |
| `id` | string | Creem Checkout Session ID |

**示例响应**:

```json
{
  "id": "cs_test_a1b2c3d4",
  "checkout_url": "https://checkout.creem.io/pay/cs_test_a1b2c3d4"
}
```

## 3. 前端实现逻辑

### 3.1 发起支付

```javascript
async function handlePurchase(productId) {
  try {
    const response = await fetch('/api/payment/checkout', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${userToken}`
      },
      body: JSON.stringify({
        productId: productId,
        successUrl: window.location.origin + '/payment/success' // 支付成功回调页面
      })
    });

    const data = await response.json();

    if (data.checkout_url) {
      // 跳转到 Creem 支付页面
      window.location.href = data.checkout_url;
    } else {
      console.error('Failed to create checkout session');
    }
  } catch (error) {
    console.error('Payment error:', error);
  }
}
```

### 3.2 支付成功页面 (/payment/success)

当用户支付成功后，会被重定向到 `successUrl`。

**注意**:
*   页面加载时，用户的积分可能还没到账（Webhook 可能会有几秒延迟）。
*   建议在成功页面显示 "支付成功，正在确认中..." 的提示。
*   可以通过轮询用户信息接口 (`/api/user/profile`) 或等待几秒后刷新来更新用户积分显示。
*   **注意**: 支付成功后，如果是普通用户，将会自动升级为 **VIP 用户 (userLevel = 1)**。建议重新获取用户信息以更新界面显示。

**示例代码 (React)**:

```jsx
import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';

function PaymentSuccessPage() {
  const [status, setStatus] = useState('Checking payment status...');
  const navigate = useNavigate();

  useEffect(() => {
    // 轮询检查积分是否更新，或者简单地展示成功信息并提供返回按钮
    const checkStatus = async () => {
      // 获取最新用户信息
      const user = await fetchUserProfile();
      // ... 更新本地状态
    };
    
    // 延迟执行，给 Webhook 一点时间
    const timer = setTimeout(checkStatus, 3000);
    return () => clearTimeout(timer);
  }, []);

  return (
    <div className="payment-success">
      <h1>支付成功!</h1>
      <p>您的积分正在充值中，请稍候查看账户余额。</p>
      <button onClick={() => navigate('/dashboard')}>返回控制台</button>
    </div>
  );
}
```

## 4. 常见问题

*   **支付失败怎么办？**
    *   如果用户在 Creem 页面取消支付，或者支付失败，他们通常会停留在 Creem 页面或点击返回（如果配置了 cancelUrl，目前后端暂未强制要求 cancelUrl，默认可能返回原处）。
*   **本地开发测试**
    *   在本地开发时，`successUrl` 可以是 `http://localhost:3000/payment/success`。
    *   但是，**Webhook 无法回调到 localhost**。这意味着本地测试时，虽然支付流程能走通，但积分**不会自动增加**。
    *   **解决方案**: 使用内网穿透工具 (如 ngrok) 将本地端口暴露给外网，并在 Creem Dashboard 配置 Webhook 指向 ngrok 地址；或者手动触发 Webhook 逻辑进行测试。

