# 任务记录: 增加源文件下载接口 (2026-02-10)

## 1. 任务背景
用户需要一个接口来下载上传到 `voice.source-file.path` 目录下的源文件。该接口需要根据文件名进行下载，并且不进行身份验证（免登录）。

## 2. 变更内容

### 后端变更

#### 控制器修改
- 修改了 `src/main/java/com/smart/serve/controller/VoiceController.java`
- 添加了 `downloadSourceFile` 方法：
    - 路径: `GET /api/voice/source-file/{fileName:.+}`
    - 功能: 从配置的源文件路径读取文件并作为附件返回。
    - 异常处理: 如果文件不存在，返回 404。
- 添加了必要的 Import: `FileSystemResource`, `Resource`, `HttpHeaders`, `MediaType`。

#### 配置修改
- 修改了 `src/main/resources/application-dev.properties`
    - 在 `auth.filter.allowed-uris` 中添加了 `/api/voice/source-file/**`，允许免登录访问。
- 修改了 `src/main/resources/application-prd.properties`
    - 在 `auth.filter.allowed-uris` 中添加了 `/api/voice/source-file/**`，允许免登录访问。

## 3. Prompt 记录
> 增加一个下载用户上传的源文件的接口， 文件目录就是voice.source-file.path的值， 入参就是文件名，接口不检验身份
