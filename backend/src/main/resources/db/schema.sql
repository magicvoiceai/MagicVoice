-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    `email` VARCHAR(255) NOT NULL UNIQUE COMMENT '用户邮箱',
    `username` VARCHAR(100) NOT NULL COMMENT '用户名',
    `credits` INT NOT NULL DEFAULT 300 COMMENT '用户积分',
    `picture` VARCHAR(500) COMMENT '用户头像URL',
    `register_ip` VARCHAR(45) COMMENT '注册IP',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 声音模型表
CREATE TABLE IF NOT EXISTS `voice_model` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '模型ID',
    `user_id` BIGINT NOT NULL COMMENT '所属用户ID',
    `model_name` VARCHAR(255) NOT NULL COMMENT '模型名称',
    `model_desc` TEXT COMMENT '模型描述',
    `source_type` VARCHAR(50) NOT NULL COMMENT '来源类型：CLONE, DESIGN',
    `language` VARCHAR(50) COMMENT '语言',
    `clone_ref` VARCHAR(500) COMMENT '克隆参考音频路径',
    `design_ref` TEXT COMMENT '音色设计描述',
    `is_public` BOOLEAN DEFAULT FALSE COMMENT '是否公开',
    `tags` VARCHAR(500) COMMENT '模型标签',
    `use_count` INT DEFAULT 0 COMMENT '使用次数',
    `author_name` VARCHAR(255) COMMENT '作者名称',
    `author_avatar` VARCHAR(500) COMMENT '作者头像',
    `cover_url` VARCHAR(500) COMMENT '模型封面',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_source_type` (`source_type`),
    INDEX `idx_is_public` (`is_public`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='声音模型表';

-- 语音生成任务表
CREATE TABLE IF NOT EXISTS `voice_task` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '任务ID',
    `user_id` BIGINT NOT NULL COMMENT '所属用户ID',
    `model_id` BIGINT COMMENT '关联模型ID',
    `task_type` VARCHAR(50) NOT NULL COMMENT '任务类型: voice-design, voice-clone, model-generate',
    `status` VARCHAR(50) DEFAULT 'PENDING' COMMENT '状态: PENDING, PROCESSING, COMPLETED, FAILED',
    `request_params` JSON COMMENT '请求参数',
    `priority` INT DEFAULT 0 COMMENT '优先级',
    `result_asset_id` BIGINT COMMENT '生成的资产ID',
    `error_message` TEXT COMMENT '错误信息',
    `retry_count` INT DEFAULT 0 COMMENT '重试次数',
    `max_retries` INT DEFAULT 3 COMMENT '最大重试次数',
    `credits_used` INT DEFAULT 0 COMMENT '消耗积分',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_priority` (`priority`),
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='语音生成任务表';

-- 用户资产表
CREATE TABLE IF NOT EXISTS `user_assets` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '资产ID',
    `user_id` BIGINT NOT NULL COMMENT '所属用户ID',
    `asset_type` VARCHAR(50) NOT NULL COMMENT '资产类型：audio等',
    `asset_path` VARCHAR(500) NOT NULL COMMENT '资产文件路径',
    `asset_name` VARCHAR(255) COMMENT '资产名称',
    `asset_size` BIGINT COMMENT '资产大小（字节）',
    `sha256` VARCHAR(64) COMMENT '音频文件的SHA256哈希值',
    `metadata` JSON COMMENT '资产元数据',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_asset_type` (`asset_type`),
    INDEX `idx_sha256` (`sha256`),
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户资产表';

-- 产品表 (映射 Creem 产品到积分)
CREATE TABLE IF NOT EXISTS `product` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '产品ID',
    `creem_product_id` VARCHAR(255) NOT NULL UNIQUE COMMENT 'Creem平台产品ID',
    `name` VARCHAR(255) NOT NULL COMMENT '产品名称',
    `credits` INT NOT NULL COMMENT '包含积分数量',
    `price` INT NOT NULL COMMENT '价格(分)',
    `currency` VARCHAR(10) NOT NULL DEFAULT 'USD' COMMENT '货币',
    `is_active` BOOLEAN DEFAULT TRUE COMMENT '是否上架',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='产品表';

-- 订单表
CREATE TABLE IF NOT EXISTS `orders` (
    `id` BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '订单ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `product_id` BIGINT NOT NULL COMMENT '关联本地产品ID',
    `creem_checkout_id` VARCHAR(255) NOT NULL COMMENT 'Creem Checkout ID',
    `creem_order_id` VARCHAR(255) COMMENT 'Creem Order ID',
    `amount` INT NOT NULL COMMENT '支付金额',
    `currency` VARCHAR(10) NOT NULL COMMENT '货币',
    `status` VARCHAR(50) NOT NULL DEFAULT 'PENDING' COMMENT '状态: PENDING, PAID, FAILED, REFUNDED',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_creem_checkout_id` (`creem_checkout_id`),
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`product_id`) REFERENCES `product`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';
