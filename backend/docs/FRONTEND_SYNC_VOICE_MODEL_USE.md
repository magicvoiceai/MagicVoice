# 前端同步文档：使用模型生成语音

## 1. 概述
前端可以调用此接口使用已有的声音模型（自己创建的或他人公开的）生成语音。这是一个异步任务。

## 2. API 接口

### 使用模型生成
- **URL**: `/api/voice/models/generate`
- **Method**: `POST`
- **Content-Type**: `application/json`
- **Body**:
  ```json
  {
    "modelId": 123,           // 模型 ID (必需)
    "targetText": "要生成的文本内容", // 目标文本 (必需)
    "language": "Chinese"     // 目标语言 (可选，默认为 Chinese)
  }
  ```
- **Response**:
  - **Success (200)**: 返回任务 ID (String)
    ```text
    101
    ```
  - **Error (401)**: 用户未登录
  - **Error (403)**: 无权使用该模型 (非所有者且未公开)
  - **Error (500)**: 服务器错误

### 查询任务状态 (现有接口)
- **URL**: `/api/voice/task/{taskId}`
- **Method**: `GET`
- **Response**:
  ```json
  {
    "id": 101,
    "userId": 1,
    "modelId": 123,           // 关联的模型ID
    "taskType": "model-generate", // 任务类型
    "status": "COMPLETED",    // PENDING, PROCESSING, COMPLETED, FAILED
    "resultAssetId": 456,     // 生成后的资源ID
    "errorMessage": null,
    "createdAt": "...",
    "updatedAt": "..."
  }
  ```

## 3. 前端逻辑建议
1.  在模型列表或详情页，提供 "使用此模型生成" 的按钮。
2.  点击后弹出对话框或跳转到生成页面，要求用户输入 `targetText`。
3.  调用 `POST /api/voice/models/generate` 接口提交请求。
4.  获取返回的 `taskId`，并开始轮询任务状态。
5.  当任务状态变为 `COMPLETED` 时，可以使用 `resultAssetId` 获取生成的音频文件（通过现有的资产接口）。
6.  注意处理 403 错误，提示用户无权使用该模型。
