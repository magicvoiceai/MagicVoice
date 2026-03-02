# 任务日志 2026-02-11: 源文件路径存储优化

## 任务描述
将 `source_audio_path`、`target_audio_path` 和 `ref_audio_path` 改成只保存文件名即可。

## Prompt
> source_audio_path、target_audio_path、 ref_audio_path 改成只保存文件名即可

## 变更内容

### 后端
1.  **`VoiceController.java`**:
    *   修改 `saveFileWithSha256` 方法，使其返回文件名（如 `sha256.wav`）而不是绝对路径。
    *   在 `voiceClone` 和 `voiceConvert` 接口中，将返回的文件名存入 `params` Map 中。

2.  **`VoiceTaskProcessor.java`**:
    *   注入 `voice.source-file.path` 配置项。
    *   新增 `resolveSourcePath` 方法，用于解析文件路径。
        *   如果是绝对路径（兼容旧数据），直接返回。
        *   如果是文件名，拼接 `sourceFilePath` 生成完整路径。
    *   在 `processVoiceClone` 和 `processVoiceConvert` 中使用 `resolveSourcePath` 处理音频路径参数。

## 影响范围
*   数据库 `voice_task` 表的 `request_params` 字段：新任务将存储文件名，旧任务保持绝对路径。
*   API `GET /api/voice/task/{id}` 和 `GET /api/voice/tasks`：返回的 `request_params` 中相关字段变为文件名。

## 验证
*   后端逻辑已更新，能够正确处理文件名和绝对路径，保证了新旧数据的兼容性。
