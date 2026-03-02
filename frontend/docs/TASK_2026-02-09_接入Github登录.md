# 接入 GitHub 登录任务记录

## 任务背景
在登录页面接入 GitHub 第三方登录，替换原有的“暂未实现”提示，实现完整的 OAuth2 登录流程。

## 完成时间
2026-02-09

## 变更内容

### 1. 环境变量配置
- 在 `.env.development` 和 `.env.production` 中添加了 `VITE_GITHUB_CLIENT_ID`。
- 当前使用的 Client ID: `Ov23ct422LpA2G5G9M6y`

### 2. 登录页面修改 (`src/views/Login.vue`)
- **跳转逻辑**: 实现 `handleGithubLogin` 方法，构造 GitHub OAuth URL 并重定向。
- **回调处理**: 在 `onMounted` 钩子中检测 URL 中的 `code` 参数。
- **登录交互**: 
    - 获取 `code` 后自动调用 `githubLoginApi`。
    - 登录成功后更新 `authStore` 用户信息。
    - 提示登录成功并重定向到目标页面或首页。
    - 清除 URL 中的敏感参数。

### 3. API 完善
- 确认 `src/api/auth.js` 中已存在 `githubLogin` 接口。

### 4. 多语言更新
- 更新 `src/locales/zh.js`，移除了 `githubLoginNotImplemented` 词条。

## GitHub OAuth App 配置信息 (参考)
- **Homepage URL**: `http://localhost:5173` (开发环境) / 生产环境域名
- **Authorization callback URL**: `http://localhost:5173/login` (开发环境) / 生产环境 `/login`
- **Scopes**: `read:user`, `user:email`

## 验证步骤
1. 点击登录页面的 "使用 GitHub 登录" 按钮。
2. 页面跳转至 GitHub 授权页。
3. 用户授权后返回 `/login?code=...`。
4. 前端自动捕获 `code` 并请求后端。
5. 登录成功，跳转至首页，显示用户信息。
