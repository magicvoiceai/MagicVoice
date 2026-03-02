# Smart-Serve 数据库

本目录包含 Smart-Serve 应用的 MySQL 数据库脚本。

## 目录结构
- `schema.sql` - 数据库和表创建脚本
- `data.sql` - 初始数据脚本（可选）
- `README.md` - 本说明文件

## 使用方法

### Docker 快速启动（推荐）

使用 Docker 快速创建 MySQL 实例并初始化数据库：



```bash
# 创建网络
docker network create magic-voice-net

# 启动 MySQL 容器
docker run -d \
  --name magic-voice-mysql \
  -e MYSQL_ROOT_PASSWORD=root123456 \
  -e MYSQL_DATABASE=magic_voice_db \
  -p 3306:3306 \
  -v "$(pwd)/schema.sql":/docker-entrypoint-initdb.d/schema.sql \
  --network magic-voice-net \
  mysql:8.0

# 查看容器状态
docker ps

# 查看日志
docker logs -f magic-voice-mysql

# 停止容器
docker stop magic-voice-mysql

# 删除容器
docker rm magic-voice-mysql

# 重新启动已停止的容器
docker start magic-voice-mysql
```

### Docker Compose 方式

创建 `docker-compose.yml` 文件：

```yaml
services:
  mysql:
    image: mysql:8.0
    container_name: magic-voice-mysql
    environment:
      MYSQL_ROOT_PASSWORD: root123456
      MYSQL_DATABASE: magic-voice_db
    ports:
      - "3306:3306"
    volumes:
      - ./schema.sql:/docker-entrypoint-initdb.d/schema.sql
      - mysql-data:/var/lib/mysql
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 10s
      timeout: 5s
      retries: 3

volumes:
  mysql-data:
```

启动服务：

```bash
docker-compose up -d
```

### 本地 MySQL

如果使用本地安装的 MySQL：

```bash
# 执行 schema 脚本
mysql -u root -p < schema.sql
```

或在 MySQL 控制台中执行：

```sql
source /path/to/schema.sql;
```

## 数据库信息

- **数据库名**: magic-voice_db
- **字符集**: utf8mb4
- **排序规则**: utf8mb4_unicode_ci
- **MySQL 版本**: 8.0+

## 数据表说明

| 表名 | 说明 |
|------|------|
| users | 用户认证和档案信息 |
| user_sessions | 用户会话管理 |
| knowledge_base | 知识库条目 |
| audio_training | 音频训练记录 |
| customer_service_logs | 客服交互日志 |
| customer_service_sessions | 客服会话记录 |

## 注意事项

- 所有表使用 `id` 作为主键（BIGINT, AUTO_INCREMENT）
- 时间戳字段使用 `created_at` 和 `updated_at`
- 已启用外键约束
- Docker 启动时 `schema.sql` 会自动执行（通过 `/docker-entrypoint-initdb.d/` 目录）
