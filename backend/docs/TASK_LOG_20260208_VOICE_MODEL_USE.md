# 任务日志：增加模型使用接口

## 任务描述
增加模型使用的接口，用户传用模型 id 与文本后，后端要检查模型是否属于当前用户，如果不属于，再检查是否公开的。之后根据模型的来源，参考前面语音克隆与音色设计的逻辑来实现，同样是异步的。
并且在任务表中增加 `model_id` 字段，任务类型新增 `model-generate`。

## 变更文件
1.  `databases/schema.sql`: `voice_task` 表增加 `model_id` 字段。
2.  `src/main/java/com/smart/serve/entity/VoiceTask.java`: 增加 `modelId` 属性。
3.  `src/main/resources/mapper/VoiceTaskMapper.xml`: 更新 SQL 语句以支持 `model_id`。
4.  `src/main/java/com/smart/serve/dto/VoiceModelUseRequest.java`: 新增 DTO。
5.  `src/main/resources/mapper/VoiceModelMapper.xml`: 增加 `incrementUseCount` 方法。
6.  `src/main/java/com/smart/serve/mapper/VoiceModelMapper.java`: 增加 `incrementUseCount` 接口。
7.  `src/main/java/com/smart/serve/service/VoiceTaskService.java`: `createTask` 方法支持 `modelId`。
8.  `src/main/java/com/smart/serve/service/VoiceModelService.java`: 增加 `generateVoiceFromModel` 方法和 `incrementUseCount` 方法。
9.  `src/main/java/com/smart/serve/controller/VoiceModelController.java`: 增加 `/api/voice/models/generate` 接口。
10. `src/main/java/com/smart/serve/task/VoiceTaskProcessor.java`: 增加 `model-generate` 任务处理逻辑。

## 关键逻辑
- **权限检查**: 在 `VoiceModelService.generateVoiceFromModel` 中检查模型是否属于当前用户或是否公开。
- **任务创建**: 创建任务时记录 `modelId`，任务类型为 `model-generate`。
- **异步处理**: `VoiceTaskProcessor` 根据任务类型 `model-generate`，获取模型信息：
    - 如果是 `CLONE` 类型，使用模型的音频文件作为 `ref_audio`，进行语音克隆。
    - 如果是 `DESIGN` 类型，使用模型的 `designRef` 作为描述，进行音色设计。
- **使用统计**: 任务成功完成后，增加模型的使用次数。

## 测试建议
- 使用自己的模型生成语音。
- 使用他人的公开模型生成语音。
- 尝试使用他人的私有模型生成语音（应失败）。
- 检查生成成功后，`voice_model` 表的 `use_count` 是否增加。
- 检查 `voice_task` 表中是否正确记录了 `model_id`。
