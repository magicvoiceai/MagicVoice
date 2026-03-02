# Docker 部署文档

本文档介绍如何在生产环境中使用 Docker 部署本项目，不使用 docker-compose。

## 1. 准备工作

确保服务器已安装 Docker。
项目根目录应包含以下文件：
- `Dockerfile`
- `.dockerignore`
- `requirements.txt`
- `main.py`
- `.env-prd` (包含必要的环境变量)

## 2. 构建镜像

在项目根目录下执行以下命令构建 Docker 镜像：

```bash
docker build -t magic-voice-model-invoke .
```

- `-t magic-voice-model-invoke`: 将镜像标记为 `magic-voice-model-invoke`。
- `.`: 指定构建上下文为当前目录。

## 3. 运行容器

运行容器时，我们需要挂载日志目录并传递环境变量。

### 方式一：使用 .env 文件 (推荐)

如果您已经配置好了 `.env` 文件，可以直接将其挂载或作为环境变量文件传递给容器。

```bash
docker run -d \
  --name magic-voice-model-invoke-app \
  --network magic-voice-net \
  -p 8000:8000 \
  --env-file .env-prd \
  -v $(pwd)/logs:/app/logs \
  --restart unless-stopped \
  magic-voice-model-invoke
```

### 方式二：手动传递环境变量

如果您不想使用 `.env` 文件，也可以通过 `-e` 参数逐个传递环境变量：

```bash
docker run -d \
  --name magic-voice-model-invoke-app \
  --network magic-voice-net \
  -p 8000:8000 \
  -e HF_TOKEN="your_token_here" \
  -e HF_SPACE_ID="your_space_id" \
  -v $(pwd)/logs:/app/logs \
  --restart unless-stopped \
  magic-voice-model-invoke
```

**参数说明：**
- `-d`: 后台运行容器。
- `--name smart-serve-app`: 指定容器名称。
- `-p 8000:8000`: 将宿主机的 8000 端口映射到容器的 8000 端口。
- `--env-file .env`: 从文件加载环境变量。
- `-v $(pwd)/logs:/app/logs`: 将宿主机的 `logs` 目录挂载到容器内的 `/app/logs`，确保日志持久化。
- `--restart unless-stopped`: 容器退出时自动重启（除非手动停止）。

## 4. 验证部署

查看容器状态：
```bash
docker ps
```

查看实时日志：
```bash
docker logs -f smart-serve-app
```

测试服务是否正常：
```bash
curl http://localhost:8000/
```
如果返回 `{"status": "running", ...}` 则说明部署成功。

## 5. 常用维护命令

停止容器：
```bash
docker stop smart-serve-app
```

删除容器：
```bash
docker rm smart-serve-app
```

删除镜像：
```bash
docker rmi smart-serve
```

进入容器内部 shell：
```bash
docker exec -it smart-serve-app /bin/bash
```
