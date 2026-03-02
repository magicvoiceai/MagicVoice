-- Smart-Serve Database Schema
-- Database: smart_serve_db

-- Create database if not exists
CREATE DATABASE IF NOT EXISTS magic_voice_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Use the database
USE magic_voice_db;

-- Drop all tables (注意：有外键约束，需要先删除子表)
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS voice_task;
DROP TABLE IF EXISTS customer_service_sessions;
DROP TABLE IF EXISTS customer_service_logs;
DROP TABLE IF EXISTS audio_training;
DROP TABLE IF EXISTS user_assets;
DROP TABLE IF EXISTS voice_reference;
DROP TABLE IF EXISTS knowledge_base;
DROP TABLE IF EXISTS user_sessions;
DROP TABLE IF EXISTS voice_model;
DROP TABLE IF EXISTS credit_log;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS product;
DROP TABLE IF EXISTS user;
SET FOREIGN_KEY_CHECKS = 1;

-- Create all tables

-- User table
CREATE TABLE user (
                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
                      email VARCHAR(255) NOT NULL UNIQUE,
                      username VARCHAR(255),
                      credits INT NOT NULL DEFAULT 300 COMMENT 'User credits',
                      user_level INT NOT NULL DEFAULT 0 COMMENT 'User Level: 0=Normal, 1=VIP',
                      picture VARCHAR(500),
                      register_ip VARCHAR(45) COMMENT '注册IP',
                      created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
                      updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                      last_login_at DATETIME DEFAULT NULL COMMENT '最后登录时间',
                      INDEX idx_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='User information table';

-- Credit log table (信用点变动记录表)
CREATE TABLE credit_log (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            user_id BIGINT NOT NULL,
                            change_amount INT NOT NULL COMMENT '变动数量',
                            balance_after INT NOT NULL COMMENT '变动后余额',
                            reason VARCHAR(255) NOT NULL COMMENT '变动原因',
                            created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                            FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
                            INDEX idx_user_id (user_id),
                            INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户信用点变动记录表';

-- Product table (产品表)
CREATE TABLE product (
                         id BIGINT AUTO_INCREMENT PRIMARY KEY,
                         creem_product_id VARCHAR(255) UNIQUE NOT NULL COMMENT 'Creem Product ID',
                         name VARCHAR(255) NOT NULL COMMENT 'Product Name',
                         credits INT NOT NULL COMMENT 'Credits amount',
                         price INT NOT NULL COMMENT 'Price in cents',
                         currency VARCHAR(10) NOT NULL DEFAULT 'USD',
                         is_active BOOLEAN DEFAULT TRUE,
                         created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                         updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                         INDEX idx_creem_product_id (creem_product_id),
                         INDEX idx_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='产品表';

-- Orders table (订单表)
CREATE TABLE orders (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        user_id BIGINT NOT NULL,
                        product_id BIGINT NOT NULL,
                        creem_checkout_id VARCHAR(255) COMMENT 'Creem Checkout Session ID',
                        creem_order_id VARCHAR(255) COMMENT 'Creem Order ID',
                        amount INT NOT NULL COMMENT 'Amount in cents',
                        currency VARCHAR(10) NOT NULL DEFAULT 'USD',
                        status VARCHAR(50) DEFAULT 'PENDING' COMMENT 'PENDING, PAID, FAILED, REFUNDED',
                        created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                        updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                        FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
                        FOREIGN KEY (product_id) REFERENCES product(id),
                        INDEX idx_user_id (user_id),
                        INDEX idx_creem_checkout_id (creem_checkout_id),
                        INDEX idx_creem_order_id (creem_order_id),
                        INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';


-- User sessions table
CREATE TABLE user_sessions (
                               id BIGINT AUTO_INCREMENT PRIMARY KEY,
                               user_id BIGINT NOT NULL,
                               session_token VARCHAR(255) UNIQUE NOT NULL,
                               refresh_token VARCHAR(255),
                               ip_address VARCHAR(45),
                               user_agent TEXT,
                               expires_at DATETIME NOT NULL,
                               created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                               updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                               FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
                               INDEX idx_user_id (user_id),
                               INDEX idx_session_token (session_token),
                               INDEX idx_expires_at (expires_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='User session management';

-- Voice reference table (音色参考表)
CREATE TABLE voice_reference (
                                 id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                 user_id BIGINT NOT NULL,
                                 audio_path VARCHAR(500) NOT NULL COMMENT '参考音频文件路径',
                                 reference_text TEXT COMMENT '参考文本内容',
                                 voice_description TEXT COMMENT '音色描述内容',
                                 voice_name VARCHAR(255) COMMENT '音色名称',
                                 is_default BOOLEAN DEFAULT FALSE COMMENT '是否为默认音色',
                                 created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                 updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                 FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
                                 INDEX idx_user_id (user_id),
                                 INDEX idx_default (user_id, is_default)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户音色参考表';

-- User assets table (用户资产表)
CREATE TABLE user_assets (
                             id BIGINT AUTO_INCREMENT PRIMARY KEY,
                             user_id BIGINT NOT NULL,
                             asset_type VARCHAR(50) NOT NULL COMMENT '资产类型：audio等',
                             asset_path VARCHAR(500) NOT NULL COMMENT '资产文件路径',
                             asset_name VARCHAR(255) COMMENT '资产名称',
                             asset_size BIGINT COMMENT '资产大小（字节）',
                             sha256 VARCHAR(64) COMMENT '音频文件的SHA256哈希值',
                             metadata JSON COMMENT '资产元数据',
                             created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                             updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                             FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
                             INDEX idx_user_id (user_id),
                             INDEX idx_asset_type (asset_type),
                             INDEX idx_sha256 (sha256)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户资产表';

-- Voice generation tasks table
CREATE TABLE voice_task (
                            id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            user_id BIGINT NOT NULL,
                            model_id BIGINT COMMENT 'Related voice model ID',
                            task_type VARCHAR(50) NOT NULL COMMENT 'voice-design, voice-clone or model-generate',
                            status VARCHAR(50) DEFAULT 'PENDING' COMMENT 'PENDING, PROCESSING, COMPLETED, FAILED',
                            request_params JSON COMMENT 'JSON string of request parameters',
                            priority INT DEFAULT 0 COMMENT 'Task priority, higher value means higher priority',
                            result_asset_id BIGINT COMMENT 'ID of the created asset in user_assets',
                            error_message TEXT,
                            retry_count INT DEFAULT 0 COMMENT 'Current retry count',
                            max_retries INT DEFAULT 3 COMMENT 'Maximum allowed retries',
                            credits_used INT DEFAULT 0 COMMENT 'Credits used for this task',
                            created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                            updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                            FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
                            INDEX idx_user_id (user_id),
                            INDEX idx_status (status),
                            INDEX idx_priority (priority)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Voice generation tasks';

-- Knowledge base table
CREATE TABLE knowledge_base (
                                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                user_id BIGINT NOT NULL,
                                category VARCHAR(255) COMMENT 'Knowledge category',
                                title VARCHAR(500) NOT NULL,
                                content TEXT NOT NULL,
                                tags VARCHAR(500) COMMENT 'Comma-separated tags',
                                is_public BOOLEAN DEFAULT FALSE,
                                view_count INT DEFAULT 0,
                                created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
                                INDEX idx_user_id (user_id),
                                INDEX idx_category (category),
                                INDEX idx_tags (tags),
                                FULLTEXT INDEX ft_content (title, content)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Knowledge base entries';

-- Audio training table
CREATE TABLE audio_training (
                                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                user_id BIGINT NOT NULL,
                                training_name VARCHAR(255) NOT NULL,
                                audio_file_url TEXT,
                                duration TEXT COMMENT 'Audio duration',
                                transcription TEXT,
                                model_used VARCHAR(100),
                                accuracy_score DECIMAL(5,2),
                                status VARCHAR(50) DEFAULT 'pending' COMMENT 'pending, processing, completed, failed',
                                error_message TEXT,
                                metadata JSON COMMENT 'Additional training metadata',
                                created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
                                INDEX idx_user_id (user_id),
                                INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Audio training records';

-- Customer service logs table
CREATE TABLE customer_service_logs (
                                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                       user_id BIGINT NOT NULL,
                                       session_id VARCHAR(255) NOT NULL,
                                       message_from VARCHAR(50) NOT NULL COMMENT 'user or system',
                                       message_text TEXT NOT NULL,
                                       llm_model VARCHAR(100),
                                       intent VARCHAR(255),
                                       confidence_score DECIMAL(5,2),
                                       response_time_ms INT COMMENT 'Response time in milliseconds',
                                       created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                       updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                       FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
                                       INDEX idx_user_id (user_id),
                                       INDEX idx_session_id (session_id),
                                       INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Customer service interaction logs';

-- Customer service sessions table
CREATE TABLE customer_service_sessions (
                                           id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                           user_id BIGINT NOT NULL,
                                           session_uuid VARCHAR(255) UNIQUE NOT NULL,
                                           start_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                                           end_time DATETIME,
                                           status VARCHAR(50) DEFAULT 'active' COMMENT 'active, closed',
                                           summary TEXT COMMENT 'Session summary',
                                           satisfaction_rating INT COMMENT 'User satisfaction rating 1-5',
                                           feedback TEXT,
                                           created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                           updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                           FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
                                           INDEX idx_user_id (user_id),
                                           INDEX idx_session_uuid (session_uuid),
                                           INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Customer service sessions';

-- Voice model table (声音模型表)
CREATE TABLE voice_model (
                             id BIGINT AUTO_INCREMENT PRIMARY KEY,
                             user_id BIGINT NOT NULL,
                             model_name VARCHAR(255) NOT NULL COMMENT '模型名称',
                             model_desc TEXT COMMENT '模型描述',
                             source_type VARCHAR(50) NOT NULL COMMENT '来源类型：CLONE, DESIGN',
                             language VARCHAR(50) COMMENT '语言',
                             clone_ref VARCHAR(500) COMMENT '克隆参考音频路径',
                             design_ref TEXT COMMENT '音色设计描述',
                             is_public BOOLEAN DEFAULT FALSE COMMENT '是否公开',
                             tags VARCHAR(500) COMMENT '模型标签',
                             use_count INT DEFAULT 0 COMMENT '使用次数',
                             author_name VARCHAR(255) COMMENT '作者名称',
                             author_avatar VARCHAR(500) COMMENT '作者头像',
                             cover_file_path VARCHAR(500) COMMENT '模型封面',
                             prompt_file_path VARCHAR(500) COMMENT '音频特征文件路径',
                             created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                             updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                             FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
                             INDEX idx_user_id (user_id),
                             INDEX idx_source_type (source_type),
                             INDEX idx_is_public (is_public)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户声音模型表';


-- Print success message
SELECT 'Database schema updated successfully!' AS status;
