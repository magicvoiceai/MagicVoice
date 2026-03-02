# 前端同步修正建议 (Frontend Synchronization Suggestions)

基于当前后端 (Smart-Serve Backend) 的架构与接口定义，以下是针对前端项目的同步开发建议与 Prompt。

## 2026-02-07 任务列表查询接口

### 接口信息
- **接口路径**: `GET /api/voice/tasks`
- **请求参数**:
    - `status` (String, 可选): 任务状态。可选值：`PENDING` (进行中), `COMPLETED` (已完成), `FAILED` (失败)。不传则查询所有。
    - `page` (Integer, 可选, 默认1): 页码。
    - `size` (Integer, 可选, 默认10): 每页大小。
- **权限**: 需携带 Token。

### 前端 Prompt
```text
实现任务列表页面，支持按“全部”、“运行中”、“已完成”、“失败”进行状态筛选。
使用 GET /api/voice/tasks 接口进行分页查询，支持向上滑动加载更多或分页器切换。
状态对应关系：
- 全部: 不传 status
- 运行中: status=PENDING
- 已完成: status=COMPLETED
- 失败: status=FAILED
展示内容包括：任务类型、创建时间、当前状态、错误信息（如果有）。

**注意接口返回结构变更**:
该接口现在返回一个包含总条数的分页对象：
```json
{
  "total": 25,
  "items": [
    { "id": 1, "taskType": "voice-design", "status": "COMPLETED", ... }
  ]
}
```
前端需从 `items` 字段获取列表数据，从 `total` 字段获取总数以驱动翻页器。
```

## 1. 认证流程适配
后端采用 **HttpOnly Cookie** 存储 JWT Token，前端需注意：
- **请求配置**: 所有 API 请求需携带 `withCredentials: true` (axios) 或 `credentials: 'include'` (fetch)，以确保 Cookie 能被自动发送。
- **Google 登录**: 前端集成 Google SDK 获取 `idToken` 后，POST 发送至 `/api/auth/google`。
- **邮件登录**: 
  - 页面 1: 输入邮箱 -> POST `/api/auth/email/send-link`
  - 页面 2: 处理邮件链接中的 `?token=xxx` -> GET `/api/auth/email/verify?token=xxx` -> 登录成功跳转首页。

## 2. 异步任务处理
语音生成接口 (`/api/voice/*`) 不会立即返回音频，而是返回任务 ID。
- **交互模式**: 提交任务 -> Loading 状态 -> 轮询 `/api/voice/task/{taskId}` -> 状态变为 `COMPLETED` -> 显示播放器/下载按钮。
- **轮询策略**: 建议间隔 2-3 秒，设置超时时间 (如 60秒)。

## 3. 资产下载接口更新
由于后端 `AssetController` 增加了基于 ID 的下载支持，前端在处理生成的音频资产时，可以直接使用 `assetId` 进行下载。

**API 变更：**
- **新接口**: `GET /api/asset/download/id/{assetId}` (推荐使用)
- **原接口**: `GET /api/asset/download/{sha256}` (依然有效)

## 4. 推荐的前端 Prompt
你可以使用以下 Prompt 指导前端 AI 助手进行开发：

```markdown
作为一个前端开发专家，请根据以下后端接口规范完善前端逻辑：

1. **API 客户端封装**:
   - 创建一个 Axios 实例，统一配置 `baseURL` 为 `/api`。
   - 必须设置 `withCredentials: true` 以支持 HttpOnly Cookie。
   - 添加响应拦截器，处理 401 未登录状态（跳转至登录页）。

2. **类型定义 (TypeScript Interfaces)**:
   - `User`: { id, username, email, credits, picture }
- `VoiceTask`: { id, status: 'PENDING'|'COMPLETED'|'FAILED', resultAssetId, error }
   - `UserAsset`: { id, assetPath, assetType }

3. **功能实现**:
   - **登录页**: 实现 Google 按钮与邮箱输入框。邮箱登录需处理 URL 参数中的 token 验证。
   - **语音克隆页**: 表单需支持文件上传 (`MultipartFile`)，字段包括 `ref_audio`, `ref_text`, `target_text`。
   - **任务状态组件**: 封装一个 `TaskPoller` Hook 或组件，接收 `taskId`，自动轮询直到任务结束，返回最终结果。

请确保代码风格简洁，并使用 React/Vue (根据你的项目实际情况) 的最佳实践。
```
