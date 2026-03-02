# 任务日志 - 2026-02-08 增加通过 ID 获取模型信息接口及优化下载逻辑

## 任务描述
在 `VoiceModelController` 中增加一个通过 ID 获取模型详情的接口，并参考 `AssetController` 优化下载接口逻辑。

## 变更内容

### 后端实现
1.  **VoiceModelService**:
    -   增加 `getModelById(userId, modelId)` 方法，实现模型元数据的查询与归属权校验。
    -   修正 `getModelFilePath` 中的路径拼接逻辑，确保返回完整的物理路径。
2.  **VoiceModelController**:
    -   增加 `GET /api/voice/models/{id}` 接口。
    -   重构 `downloadModel` 接口：
        -   使用 `FileSystemResource` 代替 `UrlResource`。
        -   引入 `Files.probeContentType` 自动探测 MIME 类型。
        -   标准化响应头设置（Content-Length, Content-Disposition）。

### 文档更新
-   **docs/FRONTEND_SYNC_VOICE_MODEL.md**: 增加获取详情接口说明。
-   **docs/README_TECH.md**: 同步更新 API 列表。

## 验证建议
1.  调用 `GET /api/voice/models/{id}`，验证是否返回正确的 JSON 元数据。
2.  调用 `GET /api/voice/models/download/{id}`，验证响应头是否包含正确的 `Content-Type` 和文件名。
