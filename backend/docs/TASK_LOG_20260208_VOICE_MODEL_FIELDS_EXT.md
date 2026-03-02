# 声音模型表字段扩展 (2026-02-08)

## 任务背景
在声音模型表 `voice_model` 中增加可见性、标签、使用次数、作者名称、作者头像和封面字段，以支持更丰富的模型展示和管理功能。

## 变更内容

### 1. 数据库变更
- 修改 `databases/schema.sql` 和 `src/main/resources/db/schema.sql`：
  - `is_public`: BOOLEAN, 默认 FALSE (私有)
  - `tags`: VARCHAR(500), 存储模型标签
  - `use_count`: INT, 默认 0
  - `author_name`: VARCHAR(255), 冗余存储作者名称
  - `author_avatar`: VARCHAR(500), 冗余存储作者头像
  - `cover_url`: VARCHAR(500), 存储模型封面 URL
  - 增加 `idx_is_public` 索引，方便查询公开模型。

### 2. 后端代码变更
- **实体类**: `VoiceModel.java` 增加了对应的 Java 属性。
- **DTO**: `VoiceModelCreateRequest.java` 增加了 `isPublic`, `tags`, `coverUrl` 字段，允许在创建模型时指定。
- **Mapper**: `VoiceModelMapper.xml` 更新了 `insert` 语句，包含所有新字段。
- **Service**: `VoiceModelService.java`
  - 在 `saveCloneModel` 和 `saveDesignModel` 中增加了自动填充作者信息（从 `user` 表获取当前用户名和头像）的逻辑。
  - 初始化 `useCount` 为 0。

## 任务 Prompt
声音模型表里要增加几个字段： 可见性（公开或私有， 默认为私有）标签、使用次数、作者名称，作者头像，封面
