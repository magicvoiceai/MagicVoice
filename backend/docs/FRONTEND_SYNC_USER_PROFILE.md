# 前端同步指南：获取用户详细信息

## 变更概述
后端新增了 `/api/user/profile` 接口，用于获取当前登录用户的完整信息，特别是包含了注册时间 (`createdAt`) 和最后登录时间 (`lastLoginAt`)。

## 接口详情

### 获取用户资料
- **API**: `GET /api/user/profile`
- **Authentication**: Required (Cookie: `smart_serve_token`)
- **Response**:
```json
{
  "id": 123,
  "email": "user@example.com",
  "username": "User Name",
  "credits": 100,
  "userLevel": 1,
  "picture": "http://...",
  "createdAt": "2026-01-01T10:00:00",
  "lastLoginAt": "2026-02-16T11:00:00",
  "authenticated": true
}
```

## 前端修改建议

### 1. 更新 API 服务
在用户相关的 API 服务文件中（如 `user.service.ts` 或 `api/user.js`）添加 `getUserProfile` 方法。

```typescript
// 示例代码
export const getUserProfile = async () => {
  return await request.get('/api/user/profile');
};
```

### 2. 更新状态管理
如果前端使用了 Vuex 或 Pinia 或 Redux，建议更新用户 Store，将 `createdAt` 和 `lastLoginAt` 保存到状态中，以便在个人中心页面展示。

### 3. 个人中心页面
在个人中心或设置页面，调用此接口并展示：
- 注册时间：格式化显示 `createdAt`
- 最后登录：格式化显示 `lastLoginAt`

### AI Prompt 示例
如果你使用 AI 辅助前端开发，可以使用以下 Prompt：
"后端新增了 `GET /api/user/profile` 接口，返回包含 `createdAt` 和 `lastLoginAt` 的完整用户信息。请更新前端的用户服务以调用此接口，并在个人中心页面展示用户的注册时间和最后登录时间。"
