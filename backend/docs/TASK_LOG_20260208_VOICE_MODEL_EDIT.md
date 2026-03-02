# 声音模型增加编辑功能 (2026-02-08)

## 任务背景
为了提升用户体验，增加对已创建声音模型的编辑功能。支持修改的字段包括：模型名称、模型描述、是否公开、标签和封面图像。

## 变更内容

### 1. DTO 层
- 新增 `VoiceModelUpdateRequest.java`：
  - `modelName`: 模型名称
  - `modelDesc`: 模型描述
  - `isPublic`: 是否公开
  - `tags`: 标签
  - `coverUrl`: 封面图像 URL

### 2. Mapper 层
- `VoiceModelMapper.java`: 增加 `update(VoiceModel voiceModel)` 接口。
- `VoiceModelMapper.xml`: 增加 `update` SQL 映射，使用动态 SQL (`<set>`) 仅更新非空字段。

### 3. Service 层
- `VoiceModelService.java`: 增加 `updateModel(Long userId, Long modelId, VoiceModelUpdateRequest request)` 方法。
  - 增加了权限校验，确保用户只能编辑属于自己的模型。
  - 支持动态更新字段。

### 4. Controller 层
- `VoiceModelController.java`: 增加 `PUT /api/voice/models/{id}` 接口。

## 任务 Prompt
声音模型增加编辑功能， 可以编辑内容： 模型名称、模型描述、是否公开， 标签、封面图像
