# Smart-Serve 后端 Docker 部署指南

本文档详细说明如何使用 Docker 部署 Smart-Serve 后端服务到生产环境。

我们提供了 `deploy.sh` 脚本来实现一键部署。该脚本会自动处理网络创建、MySQL 启动（如果需要）、镜像构建和容器启动。

## 一键部署 (推荐)

### 1. 准备环境

确保服务器已安装 Docker。

### 2. 运行部署脚本

在项目根目录下执行：

```bash
chmod +x deploy.sh
./deploy.sh
```

脚本会自动执行以下操作：
1.  检查并创建 `magic-voice-net` 网络。
2.  检查并启动 MySQL 容器（如果不存在，会自动使用 `databases/schema.sql` 初始化）。
3.  使用多阶段构建（无需本地 Maven）构建后端镜像。
4.  启动后端容器，挂载 `assets` 和 `logs` 目录。

### 3. 验证

部署完成后，后端服务将在 8080 端口运行。

```bash
# 查看日志
docker logs -f magic-voice-backend
```

---

## 手动部署步骤 (参考)

如果您需要手动分步部署，请参考以下步骤。

### 前置条件

1.  **Docker 环境**：确保服务器已安装 Docker。
2.  **网络环境**：
    ```bash
    docker network create magic-voice-net || true
    ```
3.  **数据库服务**：
    确保 MySQL 运行在 `magic-voice-net` 网络中，别名为 `magic-voice-mysql`。

### 1. 构建与启动

由于 Dockerfile 已更新为多阶段构建，您只需运行 Docker 命令：

```bash
# 构建镜像
docker build -t magic-voice-backend .

# 创建目录
mkdir -p assets logs

# 启动容器
docker run -d \
  --name magic-voice-backend \
  --network magic-voice-net \
  -p 8080:8080 \
  -v "$(pwd)/assets:/app/assets" \
  -v "$(pwd)/logs:/app/logs" \
  -e SPRING_PROFILES_ACTIVE=prd \
  -e SPRING_DATASOURCE_URL="jdbc:mysql://magic-voice-mysql:3306/magic_voice_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&sessionVariables=time_zone='%2B00:00'" \
  -e ASSET_BASE_PATH=/app/assets \
  -e LOGGING_FILE_NAME=/app/logs/magic-voice-backend.log \
  magic-voice-backend
```

### 高级配置（可选）

如果您的服务名称与默认配置不同，可以通过环境变量覆盖：

**覆盖数据库地址：**
```bash
-e SPRING_DATASOURCE_URL="jdbc:mysql://your-mysql-container:3306/magic_voice_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&sessionVariables=time_zone='%2B00:00'"
```

**覆盖 LLM 服务地址：**
```bash
-e LLM_API_BASE_URL="http://your-llm-container:8000/api"
```

**覆盖邮件配置：**
```bash
-e MAIL_HOST=smtp.example.com \
-e MAIL_USERNAME=your_email@example.com \
-e MAIL_PASSWORD=your_password
```

## 验证部署

1.  **查看容器状态**
    ```bash
    docker ps
    ```

2.  **查看日志**
    ```bash
    docker logs -f smart-serve-backend
    ```
    确保没有报错，且看到 "Started SmartServeApplication" 字样。

3.  **测试接口**
    访问 `http://localhost:8080/api/test` (如果存在测试接口) 或尝试登录。

## 常见问题

*   **连接数据库失败**：
    *   检查 MySQL 容器是否在 `magic-voice-net` 网络中。
    *   检查 MySQL 容器的别名是否为 `magic-voice-net`。如果不是，请使用环境变量 `SPRING_DATASOURCE_URL` 覆盖默认配置。
*   **文件上传失败**：
    *   检查 `assets` 目录权限，确保容器内用户有权写入。
