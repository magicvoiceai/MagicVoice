# 任务日志 2026-02-08: 增加公开模型查询接口

## 任务描述
增加一个接口 `/api/voice/models/public`，可分页查询所有公开的模型。

## 变更内容

### 后端代码
1.  **Mapper 层 (`VoiceModelMapper.java` & `VoiceModelMapper.xml`)**:
    -   新增 `selectPublicModels(int offset, int limit)`：查询所有 `is_public = 1` 的模型，按使用次数和创建时间降序排列。
    -   新增 `countPublicModels()`：统计公开模型总数。

2.  **Service 层 (`VoiceModelService.java`)**:
    -   新增 `getPublicModels(int page, int size)`：封装分页逻辑，调用 Mapper 查询公开模型。

3.  **Controller 层 (`VoiceModelController.java`)**:
    -   新增 `GET /api/voice/models/public` 接口：
        -   参数：`page` (默认 1), `size` (默认 10)。
        -   无需登录即可访问。
        -   返回 `PageResponse<VoiceModel>`。

4.  **配置 (`application-dev.properties` & `application-prd.properties`)**:
    -   将 `/api/voice/models/public` 添加到 `auth.filter.allowed-uris`，允许匿名访问。

## 验证方法
1.  **访问接口**: `GET /api/voice/models/public?page=1&size=10`
2.  **预期结果**: 返回公开的声音模型列表，包含分页信息。无需 Authorization 头。

## 关联文件
- `src/main/java/com/smart/serve/mapper/VoiceModelMapper.java`
- `src/main/resources/mapper/VoiceModelMapper.xml`
- `src/main/java/com/smart/serve/service/VoiceModelService.java`
- `src/main/java/com/smart/serve/controller/VoiceModelController.java`
- `src/main/resources/application-dev.properties`
- `src/main/resources/application-prd.properties`
