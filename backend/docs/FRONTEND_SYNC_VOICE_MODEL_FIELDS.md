# 前端同步建议：声音模型字段扩展

## 背景
后端已在声音模型 `VoiceModel` 中增加了多个字段，前端需要同步更新 DTO 定义及相关 UI。

## 修改建议

### 1. 更新 API 类型定义
在前端的代码中（如 `types.ts` 或 `api.ts`），更新 `VoiceModel` 和 `VoiceModelCreateRequest` 类型：

```typescript
export interface VoiceModel {
  id: number;
  userId: number;
  modelName: string;
  modelDesc?: string;
  sourceType: 'CLONE' | 'DESIGN';
  language?: string;
  cloneRef?: string;
  designRef?: string;
  // 新增字段
  isPublic: boolean;
  tags?: string;
  useCount: number;
  authorName?: string;
  authorAvatar?: string;
  coverUrl?: string;
  createdAt: string;
  updatedAt: string;
}

export interface VoiceModelCreateRequest {
  modelName: string;
  modelDesc?: string;
  language?: string;
  designRef?: string;
  // 新增可选字段
  isPublic?: boolean;
  tags?: string;
  coverUrl?: string;
}
```

### 2. UI 调整建议
- **创建/编辑表单**: 增加“是否公开”的开关（Switch），增加标签输入，增加封面图片上传/选择。
- **列表显示**:
  - 在声音模型卡片上显示封面 `coverUrl`。
  - 显示作者信息 `authorName` 和 `authorAvatar`。
  - 显示使用次数 `useCount`。
  - 显示公开/私有状态标识。
- **详情页**: 展示所有新增信息。

## 对应后端 API
- `POST /api/voice-models/design`: 支持传递新字段。
- `GET /api/voice-models`: 返回的数据将包含这些新字段。
