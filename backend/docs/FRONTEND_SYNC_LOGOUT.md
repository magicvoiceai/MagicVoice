# 前端同步修正建议 - 增加登出接口

## 变更背景
后端在 `AuthController` 中新增了登出接口 `/api/auth/logout`。该接口通过设置 `Set-Cookie` 头来让浏览器自动清除 HttpOnly 的 `smart_serve_token`。

## 前端修正建议

### 1. 增加登出 API 调用
在 API 管理文件中增加对 `POST /api/auth/logout` 的调用：

```typescript
/**
 * 用户登出
 */
export const logout = async () => {
  return await axios.post('/api/auth/logout');
};
```

### 2. 登出逻辑处理
在前端触发登出操作（如点击“退出登录”按钮）时，执行以下步骤：
1.  调用后端的 `/api/auth/logout` 接口。
2.  清除前端本地存储的用户信息（如 `localStorage` 或 `Vuex/Pinia` 中的状态）。
3.  重定向用户到登录页面。

```typescript
// 示例：在 Vue 组件中
const handleLogout = async () => {
  try {
    await logout();
    // 清除前端状态
    userStore.clearUserInfo();
    // 跳转到登录页
    router.push('/login');
  } catch (error) {
    console.error('登出失败:', error);
  }
};
```

### 3. 注意事项
- 由于 Token 存储在 `HttpOnly Cookie` 中，前端无法通过 JS 直接删除该 Cookie，**必须**调用后端接口由后端返回 `Max-Age=0` 的指令来清除。
- 确保请求配置了 `withCredentials: true`，以便后端能够正确识别并操作 Cookie（如果涉及跨域）。
