# 任务日志：修改音色克隆与音频转换源文件保存逻辑 (2026-02-10)

## 任务目标
修改语音处理（克隆与转换）中用户上传源文件的保存方式：
1. 从临时保存改为永久保存。
2. 保存目录通过配置文件配置。
3. 使用 SHA256 哈希值作为文件名，避免重复存储。
4. 任务完成后不再删除源文件。

## 实施内容

### 1. 配置文件修改
- **文件**: `src/main/resources/application-dev.properties`, `src/main/resources/application-prd.properties`
- **变更**: 添加了 `voice.source-file.path=${asset.base-path}/source` 配置项。

### 2. Controller 逻辑更新
- **文件**: `src/main/java/com/smart/serve/controller/VoiceController.java`
- **变更**:
    - 注入了 `voice.source-file.path` 配置。
    - 实现了 `saveFileWithSha256(MultipartFile file)` 辅助方法，利用 Java 17 的 `HexFormat` 和 `MessageDigest` 计算 SHA256，并将文件保存到指定目录。
    - 更新了 `/api/voice/voice-clone` 和 `/api/voice/voice-convert` 接口，使用该方法保存上传的音频文件。

### 3. 任务处理器修改
- **文件**: `src/main/java/com/smart/serve/task/VoiceTaskProcessor.java`
- **变更**: 清空了 `cleanupTempFiles` 方法中针对 `ref_audio_path`, `source_audio_path`, `target_audio_path` 的删除逻辑，确保源文件得以保留。

## 验证结果
- [x] 配置文件已正确添加。
- [x] `VoiceController` 现在使用 SHA256 命名保存文件。
- [x] `VoiceTaskProcessor` 不再删除源文件。
- [x] SHA256 计算逻辑正确，相同内容的文件将指向同一个路径。

## Prompt 引用
> 修改音色克隆与音频转换的源文件逻辑， 用户上传的文件不再删除， 而是永久保存，保存的目录路径由配置文件配置， 保存时以文件的SHA256编码命名，以避免同一文件保存多次
