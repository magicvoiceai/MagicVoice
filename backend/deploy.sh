#!/bin/bash

# Exit immediately if a command exits with a non-zero status
set -e

# Configuration
NETWORK_NAME="magic-voice-net"
MYSQL_CONTAINER_NAME="magic-voice-mysql"
MYSQL_IMAGE="mysql:8.0"
MYSQL_ROOT_PASSWORD="root123456"
MYSQL_DATABASE="magic_voice_db"
BACKEND_IMAGE_NAME="magic-voice-backend"
BACKEND_CONTAINER_NAME="magic-voice-backend"
BACKEND_PORT="8080"

# Colors for output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

log_info() {
    echo -e "${GREEN}[INFO] $1${NC}"
}

log_warn() {
    echo -e "${YELLOW}[WARN] $1${NC}"
}

log_error() {
    echo -e "${RED}[ERROR] $1${NC}"
}

# Check if Docker is installed
if ! command -v docker &> /dev/null; then
    log_error "未检测到 Docker，请先安装 Docker。"
    exit 1
fi


echo -e "${YELLOW}正在从 Git 获取最新代码...${NC}"
git pull
if [ $? -ne 0 ]; then
    echo -e "${RED}警告: git pull 失败，将使用本地当前代码继续构建。${NC}"
else
    echo -e "${GREEN}代码已更新。${NC}"
fi

# Ensure we are in the project root (simple check for pom.xml)
if [ ! -f "pom.xml" ]; then
    log_error "未找到 pom.xml。请在项目根目录下运行此脚本。"
    exit 1
fi

# Create Docker network
if docker network ls --format '{{.Name}}' | grep -q "^${NETWORK_NAME}$"; then
    log_info "网络 $NETWORK_NAME 已存在。"
else
    log_info "正在创建网络 $NETWORK_NAME..."
    docker network create $NETWORK_NAME
fi
# Build Backend Image
log_info "正在构建后端 Docker 镜像..."
docker build -t $BACKEND_IMAGE_NAME .

# Prepare directories
mkdir -p assets
mkdir -p logs

# Stop and remove old backend container
if [ "$(docker ps -aq -f name=$BACKEND_CONTAINER_NAME)" ]; then
    log_warn "正在停止并移除旧的后端容器..."
    docker stop $BACKEND_CONTAINER_NAME || true
    docker rm $BACKEND_CONTAINER_NAME || true
fi

# Start Backend Container
log_info "正在启动后端容器..."
docker run -d \
  --name $BACKEND_CONTAINER_NAME \
  --network $NETWORK_NAME \
  -p $BACKEND_PORT:8080 \
  -v "$(pwd)/assets:/app/assets" \
  -v "$(pwd)/logs:/app/logs" \
  -v "/tmp:/tmp" \
  -e SPRING_PROFILES_ACTIVE=prd \
  -e SPRING_DATASOURCE_URL="jdbc:mysql://$MYSQL_CONTAINER_NAME:3306/$MYSQL_DATABASE?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&sessionVariables=time_zone='%2B00:00'" \
  -e ASSET_BASE_PATH=/app/assets \
  -e LOGGING_FILE_NAME=/app/logs/magic-voice-backend.log \
  $BACKEND_IMAGE_NAME

# Verification
if [ "$(docker ps -q -f name=$BACKEND_CONTAINER_NAME)" ]; then
    log_info "部署成功！后端服务正在端口 $BACKEND_PORT 上运行。"
    log_info "您可以使用以下命令查看日志：docker logs -f $BACKEND_CONTAINER_NAME"
else
    log_error "部署失败。后端容器未运行。"
    exit 1
fi
