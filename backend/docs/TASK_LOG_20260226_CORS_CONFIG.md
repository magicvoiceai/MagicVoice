# 任务日志 2026-02-26: CORS 配置动态化

## 任务描述
将 `CorsConfig` 中的 `allowedOrigin` 硬编码值修改为从配置文件 (`application-dev.properties`, `application-prd.properties`) 中读取，并支持配置多个允许的域名。

## Prompt
> 把CorsConfig 的addAllowedOrigin 改成从配置文件里取值，同时，是可以配置多个的

## 变更内容

### 后端 (Backend)

1.  **配置文件修改**:
    -   `src/main/resources/application-dev.properties`: 添加 `cors.allowed-origins=http://localhost:3000`
    -   `src/main/resources/application-prd.properties`: 添加 `cors.allowed-origins=https://magicvoice.online,http://localhost:3000`

2.  **代码修改**:
    -   `src/main/java/com/smart/serve/config/CorsConfig.java`:
        -   注入 `@Value("${cors.allowed-origins}")` 读取配置。
        -   使用 `split(",")` 支持多域名配置。
        -   使用 `config.addAllowedOriginPattern()` 替代 `addAllowedOrigin()`，提供更强的兼容性和灵活性。

## 前端同步修正建议 (Frontend)

本次修改主要涉及后端 CORS 策略配置，前端代码通常**不需要修改**。

但是，如果前端部署在新的域名下，需要通知后端开发人员将新域名添加到对应环境（dev/prd）的 `cors.allowed-origins` 配置中，否则前端会遇到跨域错误。

**Prompt 示例（如果需要更新前端文档或配置）**:
> "后端 CORS 配置已更新，支持多域名白名单。请检查当前前端部署域名是否已包含在后端的 `cors.allowed-origins` 配置中。如果新增了部署域名（例如 https://new-domain.com），请联系后端添加。"

## 验证方法
1.  启动后端服务。
2.  确保 `application.properties` 中激活了正确的 profile (dev 或 prd)。
3.  从配置的允许域名（例如 `http://localhost:3000`）发起 API 请求，应成功返回。
4.  从**未**配置的域名发起请求，应被 CORS 策略拒绝。
