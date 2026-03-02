#!/bin/bash

# 定义变量
APP_NAME="magic-voice-model-invoke-app"
IMAGE_NAME="magic-voice-model-invoke"
NETWORK_NAME="magic-voice-net"

# 1. 更新代码
echo "正在拉取最新代码..."
git pull
if [ $? -ne 0 ]; then
    echo "代码拉取失败，请检查网络或 git 配置。"
    # 也可以选择 exit 1 终止脚本，视需求而定，这里继续尝试构建
fi

# 2. 构建镜像
echo "正在构建 Docker 镜像..."
docker build -t $IMAGE_NAME .

# 3. 准备网络
# 检查网络是否存在，不存在则创建
if ! docker network ls | grep -q "$NETWORK_NAME"; then
    echo "创建网络: $NETWORK_NAME"
    docker network create "$NETWORK_NAME"
else
    echo "网络 $NETWORK_NAME 已存在。"
fi

# 4. 停止并删除旧容器
if [ "$(docker ps -aq -f name=$APP_NAME)" ]; then
    echo "停止旧容器..."
    docker stop $APP_NAME
    echo "删除旧容器..."
    docker rm $APP_NAME
fi

# 5. 启动新容器
echo "启动新容器..."
# 使用 .env-prd 文件，挂载日志目录，连接到指定网络
docker run -d \
  --name $APP_NAME \
  --network $NETWORK_NAME \
  -p 8000:8000 \
  --env-file .env-prd \
  -v $(pwd)/logs:/app/logs \
  -v /tmp:/tmp \
  -v "$(pwd)/../backend/assets:/app/assets" \
  --restart unless-stopped \
  $IMAGE_NAME

# 6. 验证部署
echo "等待容器启动..."
sleep 5

if [ "$(docker ps -q -f name=$APP_NAME)" ]; then
    echo "部署成功！容器正在运行。"
    echo "最近的日志："
    docker logs --tail 10 $APP_NAME
else
    echo "部署可能失败，容器未运行。"
    echo "查看错误日志："
    docker logs --tail 20 $APP_NAME
fi

# 7. 清理空间
echo "正在清理悬空镜像..."
docker image prune -f
