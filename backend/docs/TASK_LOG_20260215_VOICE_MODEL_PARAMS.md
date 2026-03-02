# 任务日志：增加模型生成音频时的参数记录

## 任务描述
在使用模型生成音频时，`voice_task` 表中的 `request_params` 字段中，增加保存：`source_type` (来源)、`ref_audio_path` (参考音频)。

## 变更内容

### 后端变更
1.  **修改 `VoiceModelUseRequest.java`**
    *   新增字段 `sourceType` (String)
    *   新增字段 `refAudioPath` (String)

2.  **修改 `VoiceModelService.java`**
    *   在 `generateVoiceFromModel` 方法中，在创建任务前，将 `VoiceModel` 的 `sourceType` 和 `cloneRef` (作为参考音频路径) 填充到 `VoiceModelUseRequest` 对象中。

## 影响范围
*   `VoiceTask` 的 `request_params` JSON 结构增加了两个字段。
*   仅影响 "使用模型生成语音" (`model-generate`) 类型的任务。

## 验证方法
调用 `/api/voice/models/generate` 接口生成语音，检查数据库 `voice_task` 表中对应记录的 `request_params` 字段，确认是否包含 `"source_type"` 和 `"ref_audio_path"`。

## 原始 Prompt
```
在使用模型生成音频时，voice_task 表中的request_params 字段中，增加保存：`source_type` (来源)、`ref_audio_path' (参考音频),
```
