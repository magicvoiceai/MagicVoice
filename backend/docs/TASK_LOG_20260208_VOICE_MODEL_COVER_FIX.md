# 任务日志 - 2026-02-08 修改声音模型封面逻辑

## 任务描述
1. 将 `voice_model` 表中的 `cover_url` 字段更名为 `cover_file_path`。
2. 修改 `VoiceModelController.updateModel` 接口，支持封面图片的上传和本地保存。

## 修改内容

### 1. 数据库变更
- **文件**: `databases/schema.sql`
- **操作**: 将 `voice_model` 表的 `cover_url` 字段更名为 `cover_file_path`。

### 2. 后端代码变更
- **实体类**: `src/main/java/com/smart/serve/entity/VoiceModel.java`
    - `coverUrl` -> `coverFilePath`
- **DTO**:
    - `src/main/java/com/smart/serve/dto/VoiceModelCreateRequest.java`: `coverUrl` -> `coverFilePath`
    - `src/main/java/com/smart/serve/dto/VoiceModelUpdateRequest.java`: `coverUrl` -> `coverFilePath`
- **MyBatis Mapper**: `src/main/resources/mapper/VoiceModelMapper.xml`
    - 更新 `insert` 和 `update` SQL 语句，使用 `cover_file_path`。
- **Service 层**: `src/main/java/com/smart/serve/service/VoiceModelService.java`
    - 更新 `updateModel` 方法，增加 `MultipartFile coverFile` 参数。
    - 实现封面保存逻辑：图片保存至 `assets/{userId}/cover/`，使用 SHA256 命名。
- **Controller 层**: `src/main/java/com/smart/serve/controller/VoiceModelController.java`
    - 修改 `updateModel` 接口：
        - `consumes` 设置为 `multipart/form-data`。
        - 改为使用 `@RequestParam` 扁平化接收参数。
        - 增加 `coverFile` 文件上传支持。

## 验证建议
1. 使用工具（如 Postman）调用 `PUT /api/voice/models/{id}`。
2. 选择 `form-data` 格式，上传文件字段 `coverFile`，并设置其他可选参数（`modelName`, `modelDesc` 等）。
3. 确认响应返回成功，且服务器磁盘 `assets/{userId}/cover/` 目录下生成了对应的图片文件。
4. 检查数据库，确认 `cover_file_path` 已更新为相对路径。

## Prompt 记录
> 修改表voice_model 中的字段 cover_url 为cover_file_path , 
> 修改 'src\main\java\com\smart\serve\controller\VoiceModelController.java' 中的updateModel 接口， 封面照片是用户上传后， 在服务器上保存下来， 再把路径保存到相应字段
