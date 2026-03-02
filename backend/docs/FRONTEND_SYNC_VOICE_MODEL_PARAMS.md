# 前端同步需求：模型生成音频参数更新

## 变更概述
后端在处理 "使用模型生成语音" (`model-generate`) 任务时，会在 `VoiceTask` 的 `request_params` JSON 字段中自动增加 `source_type` (来源类型) 和 `ref_audio_path` (参考音频路径) 两个字段。

这两个字段由后端根据所选模型自动填充，前端在**发起请求时不需要**传递这两个参数。

## 前端变更建议
前端无需修改发起请求的逻辑。

如果前端有展示任务详情（包括调试信息或参数详情）的功能，可以更新对 `request_params` 的解析逻辑或类型定义，以包含这两个新字段。

## Prompt
```markdown
后端更新了 `VoiceModelUseRequest` 相关的逻辑。当调用 `/api/voice/models/generate` 生成任务时，后端会自动在任务参数 (`request_params`) 中记录 `source_type` 和 `ref_audio_path`。

请检查前端代码中是否有解析 `VoiceTask.request_params` 的逻辑。如果有，请更新 TypeScript 类型定义，增加这两个可选字段：

```typescript
interface VoiceModelUseParams {
  model_id: number;
  target_text: string;
  language?: string;
  // 新增字段 (由后端自动填充)
  source_type?: string;
  ref_audio_path?: string;
}
```

注意：前端发起请求时**不需要**传递这两个字段。
```
