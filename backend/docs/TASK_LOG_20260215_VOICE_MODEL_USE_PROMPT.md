# 任务记录：使用 Prompt 文件生成克隆语音

**日期**: 2026-02-15
**任务**: 修改使用模型生成语音的逻辑，使其通过 prompt 文件来生成。

## 任务详情

### 用户 Prompt
```
使用模型生成克隆语音时， 逻辑改为通过 prompt 文件来生成
```

### 修改内容

1.  **后端代码变更**:
    -   **Service**: `VoiceModelService` 新增 `getModelPromptAbsPath` 方法，用于获取模型关联的 prompt 文件（.pt）的绝对路径。
    -   **Task Processor**: `VoiceTaskProcessor` 中的 `processModelGenerate` 方法修改了针对 `CLONE` 类型模型的处理逻辑。
        -   **新逻辑**: 优先检查模型是否存在 prompt 文件。如果存在，则调用新的 LLM 接口 `/voice-clone-from-prompt`，传递 `prompt_file_path`。
        -   **回退逻辑**: 如果模型没有 prompt 文件（例如旧数据），则保留原有逻辑，使用原始音频文件调用 `/voice-clone` 接口，并记录警告日志。

### 接口变更 (LLM)

-   **新接口**: `/voice-clone-from-prompt`
-   **Method**: `POST`
-   **Content-Type**: `application/json`
-   **参数**:
    -   `prompt_file_path`: String (必填)
    -   `target_text`: String (必填)
    -   `language`: String (可选, 默认 Auto)

### 前端修改建议

无需前端修改。此变更为后端任务处理逻辑的优化。

### 验证计划

1.  **新模型**: 使用新创建的模型（包含 prompt 文件）进行语音生成，确认调用了 `/voice-clone-from-prompt` 接口。
2.  **旧模型**: 使用旧模型（无 prompt 文件）进行语音生成，确认回退到了 `/voice-clone` 接口并生成成功。
