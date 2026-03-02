# 前端同步建议：声音模型编辑功能

## 背景
后端已增加声音模型编辑接口 `PUT /api/voice/models/{id}`。

## 修改建议

### 1. 更新 API 类型定义
新增 `VoiceModelUpdateRequest` 类型：

```typescript
export interface VoiceModelUpdateRequest {
  modelName?: string;
  modelDesc?: string;
  isPublic?: boolean;
  tags?: string;
  coverUrl?: string;
}
```

### 2. UI 调整建议
- **编辑入口**: 在模型列表卡片或详情页增加“编辑”按钮。
- **编辑弹窗**: 复用创建模型的表单，但初值填充为当前模型的数据。
- **字段校验**: 确保必填字段（如 `modelName`）在提交前已填写。

### 3. 调用 API
使用 `PUT` 请求更新模型：

```typescript
// 示例代码
const updateModel = async (id: number, data: VoiceModelUpdateRequest) => {
  const response = await fetch(`/api/voice/models/${id}`, {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify(data)
  });
  return await response.json();
}
```
