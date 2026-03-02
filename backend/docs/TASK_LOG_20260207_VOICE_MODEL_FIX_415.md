# 任务日志 - 2026-02-07 修复 VoiceModel 415 错误并优化保存逻辑

## 任务描述
修复用户在调用 `/api/voice/models/save-clone` 时遇到的 415 Unsupported Media Type 错误，并进一步优化保存接口的参数接收方式。

## 报错信息
`status: 415, error: "Unsupported Media Type", path: "/api/voice/models/save-clone"`

## 变更内容

### 后端修复
1.  **VoiceModelController**:
    -   将 `saveCloneModel` 的参数接收方式由 `@RequestPart("data") VoiceModelCreateRequest` 修改为扁平化的 `@RequestParam`。
    -   这种修改消除了对 `data` 部分 Content-Type 的强依赖，从根源上解决了 415 错误。
2.  **VoiceModelService**:
    -   适配 Service 方法签名，直接接收 String 类型的元数据。
    -   逻辑维持不变：存文件 -> 计算 SHA256 -> 存 DB。

### 文档更新
-   **docs/FRONTEND_SYNC_VOICE_MODEL.md**:
    -   更新了 `save-clone` 接口的调用示例，指引前端直接 append 字段到 `FormData`。
    -   明确了字段名一致性的重要性。

## 验证
-   前端调用时使用 `FormData` 依次 append `modelName`, `language`, `file` 等字段，不应再出现 415 错误。
-   后端能够正确解析所有扁平化参数。
