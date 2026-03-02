# 前端同步 - 公开声音模型查询接口

后端已新增公开声音模型查询接口，前端需要实现相应的展示逻辑（例如在广场页或首页展示）。

## 接口定义

### 1. 获取所有公开声音模型
- **URL**: `/api/voice/models/public`
- **Method**: `GET`
- **Auth**: 无需登录 (Public Access)
- **Params**:
  - `page` (int, default: 1): 页码
  - `size` (int, default: 10): 每页数量
- **Response**: `PageResponse<VoiceModel>`
  ```json
  {
      "items": [
          {
              "id": 123,
              "modelName": "Deep Voice",
              "modelDesc": "A deep male voice",
              "sourceType": "CLONE",
              "language": "en-US",
              "isPublic": true,
              "useCount": 50,
              "authorName": "John Doe",
              "authorAvatar": "http://...",
              "coverFilePath": "1/cover/..."
          }
      ],
      "total": 100
  }
  ```

## 前端任务清单

1.  **API 服务**:
    - 在 `src/services/voiceModelService.ts` (或其他对应文件) 中添加 `getPublicVoiceModels` 方法。
    
    ```typescript
    // 示例代码
    export const getPublicVoiceModels = async (page: number = 1, size: number = 10) => {
      const response = await api.get(`/voice/models/public`, {
        params: { page, size }
      });
      return response.data;
    };
    ```

2.  **页面开发**:
    - 创建或更新"模型广场"页面 (`/explore` 或 `/models/public`)。
    - 调用 `getPublicVoiceModels` 获取数据并渲染列表。
    - 实现分页加载或无限滚动。
    - 模型卡片点击可查看详情（详情页接口 `GET /api/voice/models/{id}` 需确保支持查看非自己的公开模型，目前后端已支持）。

3.  **权限处理**:
    - 该页面应允许未登录用户访问。
