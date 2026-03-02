# 前端同步修正建议：源文件路径变更

## 变更背景
后端已修改 `voice-clone` 和 `voice-convert` 任务的参数存储方式，将 `ref_audio_path`、`source_audio_path` 和 `target_audio_path` 字段改为仅存储文件名（如 `sha256.wav`），而不再存储服务器的绝对路径。

## 影响接口
*   `GET /api/voice/task/{id}`
*   `GET /api/voice/tasks`

## 前端变更建议

如果前端在展示任务详情时使用了 `request_params` 中的上述字段：

1.  **不再需要解析路径**: 如果之前需要从绝对路径中提取文件名，现在可以直接使用该字段值。
2.  **兼容性处理**: 由于旧数据仍然包含绝对路径，建议前端做兼容处理。
    *   如果值包含路径分隔符（`/` 或 `\`），则视为旧数据，提取文件名。
    *   否则直接视为文件名。
3.  **下载链接**: 构建源文件下载链接时，可以直接拼接：`/api/voice/source-file/{filename}`。

## Prompt 示例

```markdown
后端已更新任务参数存储逻辑，`request_params` 中的 `ref_audio_path`、`source_audio_path` 和 `target_audio_path` 现在仅返回文件名（例如 `file.wav`），但也可能包含旧数据的绝对路径。

请检查前端代码中对这些字段的使用：
1. 确保在展示文件名或构建下载链接时，能够同时处理纯文件名和绝对路径。
2. 下载链接应统一指向 `/api/voice/source-file/{filename}`。
```
