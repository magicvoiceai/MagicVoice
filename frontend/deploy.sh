#!/bin/bash

# =================================================================
# Smart-Serve 前端一键部署脚本 (Ubuntu)
# =================================================================

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 配置变量
CONTAINER_NAME="magic-voice-frontend"
IMAGE_NAME="magic-voice-frontend"
NETWORK_NAME="magic-voice-net"
HOST_PORT=80

# 0. 脚本自检：检查 deploy.sh 本身是否有变动
if [ -n "$(git status --porcelain deploy.sh)" ]; then
    echo -e "${RED}错误: 检测到 deploy.sh 文件有本地未提交的变动！${NC}"
    echo -e "${YELLOW}为了确保部署逻辑的一致性，请先人工 git pull 或提交变动后再执行此脚本。${NC}"
    exit 1
fi

# 获取命令行参数：git commit ID
COMMIT_ID=$1

echo -e "${GREEN}>>> 开始部署 $CONTAINER_NAME...${NC}"

# 1. 环境检查: Docker & Git
if ! command -v git &> /dev/null; then
    echo -e "${YELLOW}未检测到 Git，尝试安装...${NC}"
    sudo apt-get update
    sudo apt-get install -y git
    echo -e "${GREEN}Git 安装完成。${NC}"
fi

if ! command -v docker &> /dev/null; then
    echo -e "${YELLOW}未检测到 Docker，尝试安装...${NC}"
    sudo apt-get update
    sudo apt-get install -y apt-transport-https ca-certificates curl software-properties-common
    curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo apt-key add -
    sudo add-apt-repository "deb [arch=amd64] https://download.docker.com/linux/ubuntu $(lsb_release -cs) stable"
    sudo apt-get update
    sudo apt-get install -y docker-ce
    sudo systemctl start docker
    sudo systemctl enable docker
    echo -e "${GREEN}Docker 安装完成。${NC}"
else
    echo -e "${GREEN}Docker 已安装。${NC}"
fi

# 2. 更新/切换代码
if [ -n "$COMMIT_ID" ]; then
    echo -e "${YELLOW}正在切换到指定版本: $COMMIT_ID ...${NC}"
    git fetch --all
    git checkout "$COMMIT_ID"
    if [ $? -ne 0 ]; then
        echo -e "${RED}错误: 切换到版本 $COMMIT_ID 失败，请检查 commit ID 是否正确。${NC}"
        exit 1
    fi
    echo -e "${GREEN}已成功切换到版本: $COMMIT_ID${NC}"
else
    echo -e "${YELLOW}未指定版本，正在拉取最新代码...${NC}"
    git pull
    if [ $? -ne 0 ]; then
        echo -e "${RED}警告: git pull 失败，将使用本地当前代码继续构建。${NC}"
    else
        echo -e "${GREEN}代码已更新至最新。${NC}"
    fi
fi

# 3. 检查必要文件
if [ ! -f "Dockerfile" ] || [ ! -f "nginx.conf" ]; then
    echo -e "${RED}错误: 当前目录下缺少 Dockerfile 或 nginx.conf。请在项目根目录下运行此脚本。${NC}"
    exit 1
fi

# 5. 创建网络 (如果不存在)
if ! docker network ls | grep -q "$NETWORK_NAME"; then
    echo -e "${YELLOW}创建 Docker 网络: $NETWORK_NAME...${NC}"
    docker network create $NETWORK_NAME
fi

# 6. 构建镜像
echo -e "${YELLOW}正在构建 Docker 镜像: $IMAGE_NAME...${NC}"
docker build -t $IMAGE_NAME .

if [ $? -ne 0 ]; then
    echo -e "${RED}镜像构建失败，请检查 Dockerfile 或网络连接。${NC}"
    exit 1
fi

# 4. 清理旧容器和镜像
echo -e "${YELLOW}正在清理旧容器...${NC}"
if [ "$(docker ps -aq -f name=^/${CONTAINER_NAME}$)" ]; then
    docker rm -f $CONTAINER_NAME
    echo -e "${GREEN}旧容器已删除。${NC}"
fi

# 7. 运行容器
echo -e "${YELLOW}正在启动容器...${NC}"
docker run -d \
  --name $CONTAINER_NAME \
  --network $NETWORK_NAME \
  -p $HOST_PORT:80 \
  --restart always \
  $IMAGE_NAME

# 7. 清理空间
echo "正在清理悬空镜像..."
docker image prune -f

if [ $? -eq 0 ]; then
    echo -e "${GREEN}==================================================${NC}"
    echo -e "${GREEN}部署成功！${NC}"
    echo -e "${GREEN}前端服务已在端口 $HOST_PORT 启动。${NC}"
    echo -e "${GREEN}您可以访问 http://localhost:$HOST_PORT 查看。${NC}"
    echo -e "${YELLOW}注意: 请确保 nginx.conf 中的后端地址正确。${NC}"
    echo -e "${GREEN}==================================================${NC}"
else
    echo -e "${RED}容器启动失败。${NC}"
    exit 1
fi
