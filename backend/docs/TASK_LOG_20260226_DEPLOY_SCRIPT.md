# Task Log: 2026-02-26 创建一键部署脚本

## 1. 任务要求 (Prompts)
- "我部署的系统为ubuntu, 为本项目创建一键部署的脚本"
- "不对，我要使用的是docker , 不用docker compose, 参考DEPLOY_DOCKER.md 文件来实现"
- "把deploy.sh 中的日志使用中文"

## 2. 任务概述
为项目创建适用于 Ubuntu 环境的一键部署脚本，简化部署流程，实现无需本地 Maven 环境的 Docker 部署。

## 3. 修改内容

### 3.1 脚本创建
- 创建 `deploy.sh` 脚本。
- **功能**:
    - 自动检查 Docker 环境。
    - 自动创建 Docker 网络 `magic-voice-net`。
    - 自动检查并启动 MySQL 容器（包含初始化）。
    - 自动构建后端镜像。
    - 自动启动后端容器（挂载 assets/logs）。
- **汉化**: 脚本内的所有日志输出已修改为中文。

### 3.2 Dockerfile 优化
- 修改为 **Multi-stage Build** (多阶段构建)。
- **Stage 1**: 使用 `maven:3.9-eclipse-temurin-17` 编译源码。
- **Stage 2**: 使用 `eclipse-temurin:17-jre` 运行 Jar 包。
- **效果**: 部署服务器不再需要安装 JDK 和 Maven。

### 3.3 文档更新
- 更新 `docs/DEPLOY_DOCKER.md`:
    - 新增 `deploy.sh` 使用指南。
    - 更新手动部署步骤以匹配多阶段构建。
- 更新 `docs/README_TECH.md`:
    - 简述部署方式更新。

## 4. 使用方法
```bash
chmod +x deploy.sh
./deploy.sh
```
