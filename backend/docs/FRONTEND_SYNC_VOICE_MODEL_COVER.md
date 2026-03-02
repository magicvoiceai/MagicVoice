# 前端同步修正建议 - 声音模型封面上传

## 变更背景
后端修改了声音模型封面字段名，并更新了 `updateModel` 接口，使其从原本的 JSON 接收图片 URL 改为通过 `multipart/form-data` 接收图片文件上传。

## 字段名变更
- 数据库及 DTO 字段由 `coverUrl` 变更为 `coverFilePath`。

## 接口修正建议

### 1. 更新模型接口 (PUT /api/voice/models/{id})
接口现在接收 `multipart/form-data` 而不是 JSON。

```typescript
/**
 * 更新声音模型
 * @param id 模型 ID
 * @param formData 包含 coverFile(文件), modelName, modelDesc, isPublic, tags 的 FormData 对象
 */
export const updateVoiceModel = async (id: number, formData: FormData) => {
  return await axios.put(`/api/voice/models/${id}`, formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  });
};
```

### 2. 前端调用示例
在 Vue/React 组建中处理上传：

```typescript
const handleUpdate = async () => {
  const formData = new FormData();
  if (selectedFile) {
    formData.append('coverFile', selectedFile);
  }
  formData.append('modelName', name.value);
  formData.append('modelDesc', desc.value);
  formData.append('isPublic', String(isPublic.value));
  formData.append('tags', tags.value);

  try {
    const res = await updateVoiceModel(modelId, formData);
    // 处理结果
  } catch (error) {
    // 错误处理
  }
};
```

### 3. 注意事项
- 即使不更新封面，调用 `updateModel` 时也应使用 `FormData` 格式。
- 后端字段已改为 `coverFilePath`，前端展示图片时需根据后端返回的相对路径拼接基础服务地址（如 `/api/asset/download/...` 或静态资源路径）。
