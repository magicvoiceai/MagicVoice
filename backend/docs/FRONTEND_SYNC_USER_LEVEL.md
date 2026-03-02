# 前端同步指南：用户层级与充值 (2026-02-15)

## 概述
后端已增加用户层级功能。新用户默认为普通用户 (Level 0)，充值后自动升级为 VIP 用户 (Level 1)。

## 接口变更

### 1. 登录响应
**接口**: `/api/auth/google`, `/api/auth/github`, `/api/auth/email/verify`
**变更**: 响应 JSON 中新增 `userLevel` 字段。
**示例**:
```json
{
  "token": "eyJhbG...",
  "username": "user123",
  "email": "user@example.com",
  "message": "登录成功",
  "credits": 300,
  "isNewUser": false,
  "userLevel": 0  // 0: 普通用户, 1: VIP
}
```

### 2. 充值接口
**接口**: `POST /api/user/recharge`
**请求参数**:
```json
{
  "amount": 100
}
```
**响应**:
```json
{
  "message": "充值成功",
  "credits": 400,
  "userLevel": 1
}
```

## 前端适配建议

1.  **用户信息存储**:
    - 在登录成功后，将 `userLevel` 存储在本地状态管理（如 Redux/Vuex）或 LocalStorage 中。

2.  **UI 显示**:
    - 根据 `userLevel` 显示不同的用户徽章或标签（如 "VIP" 图标）。
    - 针对 VIP 用户，可以显示专属功能入口或样式。

3.  **充值流程**:
    - 调用 `/api/user/recharge` 成功后，更新本地存储的 `credits` 和 `userLevel`。
    - 如果充值前 `userLevel` 为 0，充值后变为 1，应提示用户 "恭喜升级为 VIP"。

## 示例代码 (React)
```javascript
// 登录成功处理
const handleLoginSuccess = (response) => {
  const { token, userLevel, credits } = response.data;
  localStorage.setItem('token', token);
  setUser({ ...user, level: userLevel, credits });
};

// 充值处理
const handleRecharge = async (amount) => {
  try {
    const res = await api.post('/api/user/recharge', { amount });
    const { credits, userLevel } = res.data;
    
    // 更新本地状态
    setUser(prev => ({ ...prev, credits, level: userLevel }));
    
    if (userLevel === 1) {
      toast.success('充值成功！您已成为尊贵的 VIP 用户！');
    }
  } catch (error) {
    toast.error('充值失败');
  }
};
```
