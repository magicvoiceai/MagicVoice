# 任务日志 - 2026-02-08 增加声音模型音频下载接口

## 任务描述
在 `VoiceModelController` 中增加一个接口，允许用户通过模型 ID 下载对应的克隆模型参考音频。

## 变更内容

### 后端实现
1.  **VoiceModelService**:
    -   增加 `getModelFilePath(userId, modelId)` 方法。
    -   实现严格的归属权校验，确保用户只能下载属于自己的模型。
    -   增加类型检查，仅 `CLONE` 类型的模型（含 `clone_ref` 路径）允许获取路径。
2.  **VoiceModelController**:
    -   增加 `GET /api/voice/models/download/{id}` 接口。
    -   利用 `UrlResource` 读取物理文件并以流的形式返回。
    -   设置 `Content-Type: audio/wav` 和 `Content-Disposition` 下载头。

### 文档更新
-   **docs/FRONTEND_SYNC_VOICE_MODEL.md**: 记录新增的下载接口及其用途（播放/下载）。
-   **docs/README_TECH.md**: 同步更新 API 列表。

## 验证建议
-   找到一个已成功保存的克隆模型 ID。
-   调用 `GET /api/voice/models/download/{id}`。
-   浏览器应自动开始下载音频文件，或在前端音频播放器中能够正常播放该流。
