# 任务日志：克隆模型音频存储逻辑优化 (2026-02-11)

## 任务背景
为了统一管理声音源文件，需要将克隆模型 (VoiceModel) 的 `cloneRef` 存放方式从“相对路径”改为“仅存放文件名”。同时，物理文件应存放在 `voice.source-file.path` 指定的目录中（通常是 `assets/source`），而不是用户特定的模型目录下。

## 修改内容

### 1. 后端逻辑修改 (`VoiceModelService.java`)
- **配置注入**: 引入了 `${voice.source-file.path}` 配置项。
- **保存逻辑优化 (`saveCloneModel`)**:
    - 文件存储位置改为 `sourceFilePath` 目录下，文件名使用 `SHA256 + 原始后缀`。
    - 数据库字段 `cloneRef` 仅存储文件名，不再包含 `userId/model/` 等路径信息。
- **路径解析优化 (`getModelFilePath`)**:
    - 增加了兼容性处理：
        - 如果 `cloneRef` 包含 `/`，则识别为旧数据，继续从 `asset.base-path` 拼接相对路径。
        - 如果不包含 `/`，则识别为新数据，从 `voice.source-file.path` 拼接文件名。

## 影响评估
- **新创建的模型**: 音频文件将存放在 `assets/source`，且数据库中记录的是简洁的文件名。
- **现有模型**: 依然可以正常通过旧路径逻辑找到对应的音频文件，功能不受影响。
- **LLM 任务处理**: `VoiceTaskProcessor` 内部调用了 `getModelFilePath`，因此模型生成任务（`model-generate`）可以无缝适配。

## 验证步骤
1. 调用克隆模型保存接口，确认：
    - 数据库中 `clone_ref` 字段仅包含文件名。
    - `assets/source` 目录下生成了对应的音频文件。
2. 使用新旧模型进行语音生成测试，确认均能正常读取音频文件并调用 LLM。
