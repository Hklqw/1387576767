-- =============================================
-- 数据库更新脚本 - 商城系统新功能
-- 适用于: 商家角色、商品归属、客服聊天功能
-- =============================================

USE online_mall;

-- =============================================
-- 1. 用户表: 添加商家字段 (如果不存在)
-- =============================================
ALTER TABLE users ADD COLUMN IF NOT EXISTS company_name VARCHAR(100);
ALTER TABLE users ADD COLUMN IF NOT EXISTS license_code VARCHAR(50);

-- =============================================
-- 2. 商品表: 添加卖家字段 (如果不存在)
-- =============================================
-- 检查并添加 seller_id 字段
SET @exist := (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
               WHERE TABLE_SCHEMA = 'online_mall' 
               AND TABLE_NAME = 'products' 
               AND COLUMN_NAME = 'seller_id');
SET @sql := IF(@exist = 0, 
    'ALTER TABLE products ADD COLUMN seller_id BIGINT DEFAULT NULL', 
    'SELECT "seller_id already exists"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加 seller_type 字段
SET @exist := (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS 
               WHERE TABLE_SCHEMA = 'online_mall' 
               AND TABLE_NAME = 'products' 
               AND COLUMN_NAME = 'seller_type');
SET @sql := IF(@exist = 0, 
    'ALTER TABLE products ADD COLUMN seller_type VARCHAR(20) DEFAULT ''OFFICIAL''', 
    'SELECT "seller_type already exists"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- =============================================
-- 3. 创建聊天消息表
-- =============================================
CREATE TABLE IF NOT EXISTS chat_messages (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    sender_id BIGINT NOT NULL,
    receiver_id BIGINT NOT NULL,
    content TEXT,
    message_type VARCHAR(20) DEFAULT 'TEXT',
    order_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (sender_id) REFERENCES users(id),
    FOREIGN KEY (receiver_id) REFERENCES users(id),
    FOREIGN KEY (order_id) REFERENCES orders(id)
);

-- =============================================
-- 4. 验证更新结果
-- =============================================
SELECT '=== 更新验证 ===' AS Info;
SELECT '用户表字段:' AS Info;
SHOW COLUMNS FROM users WHERE Field IN ('company_name', 'license_code');

SELECT '商品表字段:' AS Info;
SHOW COLUMNS FROM products WHERE Field IN ('seller_id', 'seller_type');

SELECT '聊天表:' AS Info;
SHOW TABLES LIKE 'chat_messages';

SELECT '=== 更新完成 ===' AS Info;
