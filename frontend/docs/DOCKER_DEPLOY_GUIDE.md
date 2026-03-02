# Docker 部署详细操作文档

本项目前端采用 Vue 3 开发，使用 Docker 进行容器化部署。部署方案采用 Nginx 托管构建后的静态资源，并通过反向代理转发 API 请求。

## 1. 架构说明

*   **构建阶段 (Build Stage)**: 使用 `node:18-alpine` 镜像编译生成静态文件。
*   **运行阶段 (Production Stage)**: 使用 `nginx:stable-alpine` 镜像提供高性能 HTTP 服务。
*   **反向代理**: Nginx 监听 80 端口，将 `/api` 请求转发至后端服务。
*   **路由支持**: 已配置 `try_files` 以支持 Vue Router 的 `history` 模式。

## 2. 准备工作

确保你的服务器已安装：
*   **Docker**: [官方安装指南](https://docs.docker.com/get-docker/)

## 3. 配置文件说明

*   `Dockerfile`: 多阶段构建定义。
*   `nginx.conf`: Nginx 运行配置（含 API 代理、Gzip、SPA 支持）。
*   `.dockerignore`: 构建忽略规则。

## 4. 快速部署步骤

### 方案 A：一键部署脚本 (推荐)

项目根目录下提供了 `deploy.sh` 脚本，适用于 Ubuntu 系统，可自动完成环境检查、镜像构建和容器运行。

1.  **赋予执行权限**:
    ```bash
    chmod +x deploy.sh
    ```
2.  **运行脚本**:
    *   **发布最新代码**:
        ```bash
        ./deploy.sh
        ```
    *   **发布指定版本 (git commit)**:
        ```bash
        ./deploy.sh <commit_id>
        ```

3.  **脚本自检**:
    *   执行时若检测到 `deploy.sh` 脚本本身有本地修改，会提示中止。请确保脚本已提交或执行 `git pull` 后再运行。

### 方案 B：手动分步部署

#### 第一步：修改后端 API 地址

在 `nginx.conf` 中，将 `proxy_pass` 修改为你的后端服务地址。

```nginx
location /api {
    proxy_pass http://<你的后端IP或域名>:8080;
    ...
}
```

### 第二步：构建镜像

在项目根目录下执行：

```bash
docker build -t magic-voice-frontend .
```

### 第三步：启动容器

```bash
docker run -d \
  --name magic-voice-frontend \
  --network magic-voice-net \
  -p 80:80 \
  --restart always \
  magic-voice-frontend
```

参数说明：
- `-d`: 后台运行。
- `--name`: 容器名称。
- `-p 80:80`: 将宿主机的 80 端口映射到容器的 80 端口。
- `--restart always`: 容器退出时总是自动重启。

## 5. 常用维护命令

| 操作 | 命令 |
| :--- | :--- |
| 查看状态 | `docker ps` |
| 查看日志 | `docker logs -f magic-voice-frontend` |
| 停止容器 | `docker stop magic-voice-frontend` |
| 启动容器 | `docker start magic-voice-frontend` |
| 删除容器 | `docker rm -f magic-voice-frontend` |
| 更新部署 | 重复“构建镜像”和“启动容器”步骤 |

## 6. 注意事项

1.  **网络互通**: 如果后端也运行在 Docker 中，建议创建一个 Docker 网络并让两个容器加入，此时 `proxy_pass` 可以直接使用后端容器名。
    ```bash
    docker network create app-network
    docker run --network app-network ...
    ```
2.  **环境变量**: 
    *   前端代码中的变量（如 `VITE_API_BASE_URL`）必须在**构建阶段**注入。
    *   Docker 构建时会自动读取 `.env.production` 文件。如果需要临时修改，可以在构建前修改该文件。
    *   **注意**: 容器启动后，修改容器内的 `.env` 文件是无效的，因为变量已经固化在打包后的 JS 文件中。
3.  **HTTPS**: 如果需要支持 HTTPS，建议在外部使用 Nginx 做反向代理或在宿主机配置 SSL 证书。
