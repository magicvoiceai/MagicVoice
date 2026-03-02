# 任务记录：增加音频特征字段及提取逻辑

**日期**: 2026-02-14
**任务**: 修改模型表，增加字段：音频特征，记录音频特征文件名，用户创建模型时，通过接口去获取音频的特征值。

## 任务详情

### 用户 Prompt
```
修改模型表， 增加字段： 音频特征， 记录音频特征文件名，  用户创建模型时，通过接口去获取音频的特征值。 
...
```

### 修改内容

1.  **数据库变更**:
    -   `voice_model` 表增加 `prompt_file_path` 字段 (VARCHAR(500))。
    -   更新了 `databases/schema.sql`。

2.  **后端代码变更**:
    -   **实体类**: `VoiceModel` 增加 `promptFilePath` 属性。
    -   **Mapper**: `VoiceModelMapper.xml` 更新 `insert` 语句，包含 `prompt_file_path`。
    -   **配置**: 新增 `RestTemplateConfig` 以支持 HTTP 请求。
    -   **Service**: `VoiceModelService` 新增 `extractVoiceClonePrompt` 方法，调用外部接口 `/api/extract-voice-clone-prompt`。
    -   **Service**: `saveCloneModel` 方法调用提取特征接口。**无需前端传递参考文本**。
    -   **Service**: **新增逻辑**：将提取到的临时 prompt 文件移动到 `assets/source/` 目录下，并重命名为 `sha256.pt`，数据库中仅存储文件名。
    -   **Controller**: `VoiceModelController` 保持原样（无需新增 `refText` 参数）。

### 数据库 SQL

请手动执行以下 SQL 更新数据库结构：

```sql
ALTER TABLE voice_model ADD COLUMN prompt_file_path VARCHAR(500) COMMENT '音频特征文件路径' AFTER cover_file_path;
```

### 前端修改建议

无需前端修改。后端自动处理音频特征提取。
