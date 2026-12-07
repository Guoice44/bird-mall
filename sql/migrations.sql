-- ============================================================
-- 拾光集电商平台 · 增量升级脚本（在已有数据库上执行）
-- 特点：可重复执行。MySQL 8 不支持 ADD COLUMN IF NOT EXISTS，
--       这里用存储过程先查 information_schema，再动态执行 DDL。
-- 执行方式：mysql -u root -p ecommerce_platform < sql/migrations.sql
-- ============================================================

USE `ecommerce_platform`;

DROP PROCEDURE IF EXISTS `add_column_if_missing`;
DROP PROCEDURE IF EXISTS `add_index_if_missing`;

DELIMITER $$

-- 若列不存在则新增
CREATE PROCEDURE `add_column_if_missing`(IN p_table VARCHAR(64), IN p_column VARCHAR(64), IN p_ddl TEXT)
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = p_table AND column_name = p_column
  ) THEN
    SET @ddl = CONCAT('ALTER TABLE `', p_table, '` ADD COLUMN ', p_ddl);
    PREPARE stmt FROM @ddl;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;
  END IF;
END$$

-- 若索引不存在则新增
CREATE PROCEDURE `add_index_if_missing`(IN p_table VARCHAR(64), IN p_index VARCHAR(64), IN p_ddl TEXT)
BEGIN
  IF NOT EXISTS (
    SELECT 1 FROM information_schema.statistics
    WHERE table_schema = DATABASE() AND table_name = p_table AND index_name = p_index
  ) THEN
    SET @ddl = CONCAT('ALTER TABLE `', p_table, '` ADD ', p_ddl);
    PREPARE stmt FROM @ddl;
    EXECUTE stmt;
    DEALLOCATE PREPARE stmt;
  END IF;
END$$

DELIMITER ;

-- 1. 用户头像
CALL add_column_if_missing('sys_user', 'avatar',
  '`avatar` varchar(200) DEFAULT NULL COMMENT ''头像URL'' AFTER `phone`');

-- 1.1 用户邮箱（找回密码）
CALL add_column_if_missing('sys_user', 'email',
  '`email` varchar(100) DEFAULT NULL COMMENT ''联系邮箱（唯一，用于找回密码）'' AFTER `phone`');
CALL add_index_if_missing('sys_user', 'uk_email',
  'UNIQUE KEY `uk_email` (`email`)');

-- 1.2 找回密码验证码表
CREATE TABLE IF NOT EXISTS `password_reset_code` (
  `id`          bigint       NOT NULL AUTO_INCREMENT,
  `email`       varchar(100) NOT NULL COMMENT '目标邮箱',
  `code`        varchar(6)   NOT NULL COMMENT '6 位数字验证码',
  `expire_time` datetime     NOT NULL COMMENT '过期时间',
  `used`        tinyint      NOT NULL DEFAULT 0 COMMENT '0 未使用 / 1 已使用',
  `attempts`    int          NOT NULL DEFAULT 0 COMMENT '已输错次数',
  `create_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_reset_email` (`email`),
  KEY `idx_reset_expire` (`expire_time`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '找回密码验证码表';

-- 2. 退款双审核字段（商家初审 + 平台终审）
CALL add_column_if_missing('refund_apply', 'merchant_audit_status',
  '`merchant_audit_status` tinyint NOT NULL DEFAULT 0 COMMENT ''商家审核：0待审 1同意 2拒绝'' AFTER `status`');
CALL add_column_if_missing('refund_apply', 'admin_audit_status',
  '`admin_audit_status` tinyint NOT NULL DEFAULT 0 COMMENT ''管理员审核：0待审 1同意 2驳回'' AFTER `merchant_audit_status`');

-- 2.1 物流追踪字段（已移除自动查询功能，仅保留历史列，不再新增）

-- 3. 收藏表（老版本没有）
CREATE TABLE IF NOT EXISTS `user_favorite` (
  `favorite_id` bigint   NOT NULL AUTO_INCREMENT,
  `user_id`     bigint   NOT NULL,
  `product_id`  bigint   NOT NULL,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`favorite_id`) USING BTREE,
  UNIQUE KEY `uk_user_product` (`user_id`, `product_id`),
  KEY `idx_favorite_product` (`product_id`),
  CONSTRAINT `fk_favorite_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_favorite_product` FOREIGN KEY (`product_id`) REFERENCES `product_info` (`product_id`) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户收藏表';

-- 4. 收货地址表（老版本没有）
CREATE TABLE IF NOT EXISTS `user_address` (
  `address_id`       bigint       NOT NULL AUTO_INCREMENT,
  `user_id`          bigint       NOT NULL,
  `receiver_name`    varchar(20)  NOT NULL,
  `receiver_phone`   varchar(11)  NOT NULL,
  `receiver_address` varchar(200) NOT NULL,
  `is_default`       tinyint      NOT NULL DEFAULT 0,
  `create_time`      datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`      datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`address_id`) USING BTREE,
  KEY `fk_address_user` (`user_id`),
  CONSTRAINT `fk_address_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '收货地址表';

-- 5. 常用查询索引（订单/商品/退款均会按状态筛选）
CALL add_index_if_missing('order_info', 'idx_order_status', 'KEY `idx_order_status` (`status`)');
CALL add_index_if_missing('order_info', 'idx_order_create_time', 'KEY `idx_order_create_time` (`create_time`)');
CALL add_index_if_missing('order_item', 'idx_item_order', 'KEY `idx_item_order` (`order_id`)');
CALL add_index_if_missing('product_info', 'idx_product_status', 'KEY `idx_product_status` (`status`)');
CALL add_index_if_missing('product_info', 'idx_product_merchant', 'KEY `idx_product_merchant` (`merchant_id`)');
CALL add_index_if_missing('shopping_cart', 'idx_cart_user', 'KEY `idx_cart_user` (`user_id`)');
CALL add_index_if_missing('refund_apply', 'idx_refund_status', 'KEY `idx_refund_status` (`status`)');

DROP PROCEDURE IF EXISTS `add_column_if_missing`;
DROP PROCEDURE IF EXISTS `add_index_if_missing`;
