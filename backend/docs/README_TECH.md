  S# Smart-Serve Backend 技术文档

本文档详细描述了 Smart-Serve 后端服务的技术架构、核心功能实现、接口定义及数据库设计。

## 1. 项目概述
Smart-Serve Backend 是一个基于 Spring Boot 3 构建的高性能后端服务，主要为智能语音生成平台提供支持。系统集成了用户认证、资产管理、异步任务调度以及与 AI 模型服务（LLM Server）的交互能力。

## 2. 技术栈 (Technology Stack)

### 核心框架
- **Spring Boot 3.2.0**: 核心应用框架
- **Java 17**: 开发语言版本

### 数据存储
- **MySQL 8.0**: 关系型数据库
- **MyBatis 3.0.3**: ORM 框架 (mybatis-spring-boot-starter)
- **Alibaba Druid 1.2.20**: 数据库连接池

### 安全与认证
- **Spring Security (部分)**: 基础安全配置
- **JJWT 0.12.6**: JSON Web Token 生成与解析
- **Google API Client 2.2.0**: Google OAuth2.0 登录集成

### 工具与组件
- **Spring Email**: 邮件发送服务
- **Lombok**: 简化 Java 代码
- **Jakarta Validation**: 参数校验
- **Apache Commons Lang3**: 工具类库
- **Jackson**: JSON 处理
- **JAVE2**: 音频处理库 (ws.schild:jave-all-deps)

## 3. 系统架构 (System Architecture)

### 分层架构
系统采用标准的分层架构设计：
1.  **Controller Layer**: 处理 HTTP 请求，参数校验，响应封装。
2.  **Service Layer**: 核心业务逻辑，事务控制，数据库操作封装。
3.  **Task Layer**: 专门处理异步后台任务 (如 `VoiceTaskProcessor`)。
4.  **Mapper Layer**: 数据持久化接口，通过 MyBatis 与数据库交互。
5.  **Filter Layer**: 请求拦截，统一处理认证鉴权（LoginFilter）。

### 关键流程：异步语音任务
由于语音生成（克隆/设计）通常耗时较长，系统采用了异步任务队列机制：
1.  **提交任务**: 用户通过 API 提交任务，系统在 `voice_task` 表创建记录，状态为 `PENDING`，并立即返回任务 ID。
2.  **任务调度**: `com.smart.serve.task.VoiceTaskProcessor` 通过 `@Scheduled` 定时轮询数据库中的 `PENDING` 任务。
3.  **模型调用与结果处理**: 
    - 后端通过 `RestTemplate` 调用 AI 模型服务（接口由 `llm.api.base-url` 配置）。
    - 模型生成音频文件后，后端将其保存至本地存储，并在 `user_assets` 表创建资产记录。
    - 更新 `voice_task` 状态为 `COMPLETED` 并关联资产 ID。
    - **重试机制**: 若处理失败，系统会增加 `retry_count` 并将状态重置为 `PENDING` 以进入下一次轮询周期，直到成功或达到 `max_retries` 限制。
    - **源文件永久保存**: 用户上传的用于 `voice-clone` 和 `voice-convert` 任务的源音频文件将永久保存在 `assets/source/` 目录下（路径可配置）。为了避免重复存储，系统使用文件的 SHA256 哈希值作为文件名。数据库任务参数中仅保存文件名（而非绝对路径），提高了数据的可移植性。这些文件在任务完成后不会被删除，方便后续复用或审计。
    - **模型生成参数记录**: 对于使用模型生成音频的任务 (`model-generate`)，系统会自动在任务参数 (`request_params`) 中记录模型的来源类型 (`source_type`) 和参考音频路径 (`ref_audio_path`)，以便于后续审计和复现。
    - **注册 IP 追踪**: 所有新注册用户的客户端真实 IP 地址（通过 `X-Forwarded-For` 获取）都会被记录在 `user` 表的 `register_ip` 字段中，用于安全审计和风控。
4.  **状态查询**: 前端轮询任务状态接口，获取最终结果。

## 4. 关键功能实现

### 4.1 认证机制
系统支持两种登录方式，统一使用 JWT 进行会话管理：
- **Google OAuth**: 接收前端传来的 Google ID Token，后端验证有效性后自动注册/登录用户。
- **邮箱登录**: 
    - 发送包含一次性 Token 的登录链接到用户邮箱。
    - 用户点击链接后，后端验证 Token 有效性并完成登录。
- **JWT 管理**: 登录成功后生成 JWT，通过 `HttpOnly Cookie` 下发，有效防止 XSS 攻击。

### 4.2 资产管理 (User Assets)
- 所有生成的音频、上传的参考音频均作为"资产"统一管理。
- 记录文件路径、大小、SHA256 哈希值（用于去重）、元数据等。
- 物理文件存储在 `assets/{userId}/` 目录下。

### 4.3 声音模型管理
- 用户可以将满意的克隆或设计结果保存为持久化的“声音模型”。
- 克隆模型支持参考音频文件上传，并存储在 `assets/{userId}/model/` 目录下。
- **Prompt 优化**: 对于克隆模型，系统会自动提取参考音频的 Prompt 特征文件 (.pt) 并保存。在使用模型生成语音时，优先使用 Prompt 文件以提高生成速度和一致性。
- **计费策略**: 保存克隆模型时，会根据上传的参考音频时长（秒数）扣除等额的用户信用点。若信用点不足，将无法保存。
- **模型属性**: 支持设置模型标签 (`tags`) 和公开状态 (`is_public`)。公开模型可供所有用户访问。

### 4.4 积分系统
- 用户注册默认赠送 300 积分。
- 每次生成语音任务可配置扣除相应积分。
- **国际化**: 所有信用点变动记录 (`credit_log`) 的描述字段 (`reason`) 均统一使用英文，以便于国际化展示。

### 4.5 用户层级 (User Level)
- **普通用户 (Level 0)**: 新注册用户默认等级。
- **VIP 用户 (Level 1)**: 用户充值任意金额后自动升级，且永久有效。

### 4.6 系统通知 (System Notification)
- **新用户注册通知**: 当新用户注册（通过 Google、GitHub 或邮箱登录）成功时，系统会自动发送包含用户信息的通知邮件到配置的管理员邮箱 (`mail.system-notification-email`)。

## 5. API 接口概览

### 认证模块 (Auth)
- `POST /api/auth/google`: Google ID Token 登录
- `POST /api/auth/email/send-link`: 发送邮箱登录链接
- `GET /api/auth/email/verify`: 验证邮箱登录 Token
- `POST /api/auth/logout`: 登出 (清除 Cookie)

### 用户模块 (User)
- `GET /api/user/me`: 获取当前用户信息
- `POST /api/user/recharge`: 用户充值 (同时升级 VIP)

### 语音模块 (Voice)
- `POST /api/voice/voice-design`: 提交语音设计任务
- `POST /api/voice/voice-clone`: 提交语音克隆任务
- `GET /api/voice/task/{taskId}`: 查询任务状态及结果
- `GET /api/voice/tasks`: 分页查询任务列表 (支持 status 筛选)
- `POST /api/voice/custom-voice`: 同步语音合成接口
- `GET /api/voice/source-file/{fileName}`: 下载原始上传音频文件 (公开访问)

### 声音模型模块 (Voice Model)
- `POST /api/voice/models/save-clone`: 保存克隆模型 (支持音频上传, tags, isPublic)
- `POST /api/voice/models/save-design`: 保存音色设计模型
- `GET /api/voice/models/list`: 获取我的声音模型列表
- `GET /api/voice/models/public`: 获取所有公开的声音模型 (无需登录)
- `PUT /api/voice/models/{id}`: 更新声音模型 (支持封面上传)
- `GET /api/voice/models/{id}/cover`: 获取声音模型封面 (公开访问)
- `DELETE /api/voice/models/{id}`: 删除声音模型

### 资产模块 (Assets)
- `GET /api/asset/download/{sha256}`: 根据 SHA256 下载资产文件
- `GET /api/asset/download/id/{assetId}`: 根据资产 ID 下载资产文件
- `DELETE /api/assets/{id}`: 删除资产

## 6. 数据库设计 (Schema)

### 核心表结构
- **user**: 用户基础信息 (email, username, credits, user_level, picture, register_ip)
- **user_sessions**: 用户会话管理 (token, expires_at)
- **voice_model**: 用户声音模型表 (model_name, model_desc, source_type, language, clone_ref, design_ref)
- **voice_task**: 语音任务记录 (task_type, status, request_params, result_asset_id, retry_count, max_retries)
- **user_assets**: 用户资产表 (asset_type, asset_path, sha256)
- **voice_reference**: 用户上传的参考音色
- **knowledge_base**: 知识库 (用于 RAG 或扩展功能)
- **customer_service_***: 客服系统相关表 (sessions, logs)

## 7. 环境配置
配置文件主要位于 `application-dev.properties` 和 `application-prd.properties`，关键配置项包括：
- `server.port`: 服务端口
- `spring.datasource.*`: 数据库连接信息
- `spring.mail.*`: SMTP 邮件服务配置，包括 `mail.system-notification-email`（系统通知接收邮箱）
- `google.client.id`: Google OAuth 客户端 ID
- `llm.api.base-url`: AI 模型服务 API 根地址 (如 `http://localhost:8000/api`)
- `cors.allowed-origins`: 跨域允许域名，支持逗号分隔多个值 (如 `http://localhost:3000,https://example.com`)

## 8. 部署说明

### 一键部署 (推荐)
本项目提供了基于 Docker 的一键部署脚本 `deploy.sh`，适用于 Ubuntu 系统。详细指南请参考 [docs/DEPLOY_DOCKER.md](docs/DEPLOY_DOCKER.md)。

```bash
chmod +x deploy.sh
./deploy.sh
```

### 手动构建与运行 (本地开发)
1.  **数据库初始化**: 执行 `databases/schema.sql`。
2.  **构建**: `mvn clean package`
3.  **运行**: `java -jar target/smart-serve-backend-1.0.0.jar`

## 9. 文档管理
项目文档统一存放在 `docs/` 目录下，包括 environment 搭建指南、前端同步指南、任务日志等。
