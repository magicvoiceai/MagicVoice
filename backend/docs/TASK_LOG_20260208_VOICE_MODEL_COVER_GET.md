# 任务日志 - 2026-02-08 增加声音模型封面获取接口

## 任务描述
增加接口通过模型 ID 获取声音模型的封面图像，并确保该接口可以公开访问。

## 修改内容

### 1. Service 层变更
- **文件**: `src/main/java/com/smart/serve/service/VoiceModelService.java`
- **操作**: 
    - 增加 `getModelByIdPublic(Long modelId)` 方法，用于不校验用户 ID 的情况下获取模型信息。
    - 增加 `getModelCoverPath(Long modelId)` 方法，用于获取封面图像的物理路径。

### 2. Controller 层变更
- **文件**: `src/main/java/com/smart/serve/controller/VoiceModelController.java`
- **操作**: 
    - 增加 `@GetMapping("/{id}/cover")` 接口。
    - 逻辑：通过 Service 获取物理路径，读取文件并探测 Content-Type，以流的形式返回图片数据。

### 3. 安全配置变更
- **文件**: `src/main/resources/application-dev.properties`
- **操作**: 在 `auth.filter.allowed-uris` 白名单中增加 `/api/voice/models/*/cover`，允许未登录用户访问封面图像。

## 验证建议
1. 准备一个已设置封面的模型（ID 为 `{id}`）。
2. 在浏览器中直接访问 `http://localhost:8080/api/voice/models/{id}/cover`。
3. 验证图片是否正常显示，且无需登录。
4. 验证不存在封面或不存在模型时返回 `404`。

## Prompt 记录
> 增加接口：通过 id 获取声音模型的封面图像
> 需要公开访问的
