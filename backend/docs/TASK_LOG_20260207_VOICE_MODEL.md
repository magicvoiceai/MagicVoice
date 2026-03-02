# 任务日志 - 2026-02-07 增加“我的声音模型”模块 (最终优化版)

## 任务描述
增加“我的声音模型”模块。模型保存逻辑已完全独立于生成任务，用户可直接提交模型元数据和音频文件进行保存。

## Prompt
保存模型时，不需要taskId 的， 因为模型与生成音频是相互独立的， 所以在保存模型时，不需要检查任务的情况，只把用户提交的数据保存即可

## 变更内容

### 数据库变更
- `voice_model` 表结构维持之前的独立设计。

### 后端逻辑解耦
1.  **VoiceModelCreateRequest**: 移除了 `taskId`，增加了 `language` 字段。
2.  **VoiceModelService**:
    -   移除对 `VoiceTaskMapper` 的调用。
    -   不再校验任务状态。
    -   直接使用请求体中的 `modelName`, `modelDesc`, `language`, `designRef` 进行持久化。
3.  **VoiceModelController**:
    -   `save-clone` 接口不再解析任务 ID，仅依赖 DTO 和文件。
    -   `save-design` 接口同理。

### 文件存储
- 克隆参考音频依然通过 SHA256 算法命名并存储于 `assets/{userId}/model/` 目录下。

### 文档更新
- `docs/FRONTEND_SYNC_VOICE_MODEL.md` 已更新，指引前端移除 `taskId` 传参，并增加 `language` 字段。

## 验证建议
1.  调用 `save-clone` 接口，传入 `language`, `modelName`, `modelDesc` 以及音频文件，验证数据库记录和物理文件是否存在。
2.  调用 `save-design` 接口，验证所有元数据是否正确存入数据库。
