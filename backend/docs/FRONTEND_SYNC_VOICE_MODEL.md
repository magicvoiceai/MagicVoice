# 前端同步修正建议 Prompt

## 任务背景
后端已为“我的声音模型”模块增加了获取详情接口，并优化了下载接口行为。

## 接口变更

### 1. 保存克隆声音模型
- **URL**: `POST /api/voice/models/save-clone`
- **Content-Type**: `multipart/form-data`
- **FormData 参数**:
  - `modelName`: string (模型名称)
  - `modelDesc`: string (模型描述，可选)
  - `language`: string (语言)
  - `file`: 参考音频文件 (Binary)

### 2. 保存设计声音模型
- **URL**: `POST /api/voice/models/save-design`
- **Content-Type**: `application/json`
- **请求体**: `{ "modelName": string, "modelDesc": string, "language": string, "designRef": string }`

### 3. 获取模型详情 (新增)
- **URL**: `GET /api/voice/models/{id}`
- **说明**: 获取单个音色模型的详细元数据。

### 4. 下载模型音频文件
- **URL**: `GET /api/voice/models/download/{id}`
- **说明**: 仅针对 `CLONE` 类型模型。前端可以通过此接口获取音频流进行试听或下载。

### 5. 其他接口
- 获取我的模型列表: `GET /api/voice/models/list?page=1&size=10`
- 删除声音模型: `DELETE /api/voice/models/{id}`

## 前端同步工作清单
1.  **实现播放/下载**: 在模型列表页，针对有音频的模型，调用下载接口获取 URL 进行播放。
2.  **详情跳转**: 实现点击列表项进入详情页的功能，调用 `GET /api/voice/models/{id}`。
3.  **更新保存逻辑**: 使用扁平化的 `FormData` 调用 `save-clone`。

## 输出建议
建议前端在列表展示时，判断模型类型，如果是 `CLONE` 则展示播放按钮。
