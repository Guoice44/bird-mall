-- ============================================================
-- 拾光集电商平台 · 完整建库脚本（全新部署时执行）
-- 已有数据库请勿重复执行，改用 migrations.sql 增量升级
-- 执行方式：mysql -u root -p < sql/schema.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS `ecommerce_platform`
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE `ecommerce_platform`;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `user_favorite`;
DROP TABLE IF EXISTS `user_address`;
DROP TABLE IF EXISTS `shopping_cart`;
DROP TABLE IF EXISTS `refund_apply`;
DROP TABLE IF EXISTS `payment_record`;
DROP TABLE IF EXISTS `order_item`;
DROP TABLE IF EXISTS `order_info`;
DROP TABLE IF EXISTS `product_image`;
DROP TABLE IF EXISTS `product_info`;
DROP TABLE IF EXISTS `product_category`;
DROP TABLE IF EXISTS `merchant_info`;
DROP TABLE IF EXISTS `password_reset_code`;
DROP TABLE IF EXISTS `sys_user`;

SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------
-- 1. 用户表
-- ----------------------------
CREATE TABLE `sys_user` (
  `user_id`     bigint       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username`    varchar(50)  NOT NULL COMMENT '用户名（唯一）',
  `password`    varchar(100) NOT NULL COMMENT 'BCrypt 加密后的密码',
  `role`        varchar(20)  NOT NULL COMMENT '角色：consumer / merchant / admin',
  `phone`       varchar(11)  DEFAULT NULL COMMENT '手机号',
  `email`       varchar(100) DEFAULT NULL COMMENT '联系邮箱（唯一，用于找回密码）',
  `avatar`      varchar(200) DEFAULT NULL COMMENT '头像 URL',
  `status`      tinyint      NOT NULL DEFAULT 1 COMMENT '账号状态：1 正常 / 0 禁用',
  `create_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE KEY `idx_username` (`username`),
  UNIQUE KEY `uk_email` (`email`),
  KEY `idx_role` (`role`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';

-- ----------------------------
-- 1.1 找回密码验证码
-- ----------------------------
CREATE TABLE `password_reset_code` (
  `id`          bigint      NOT NULL AUTO_INCREMENT,
  `email`       varchar(100) NOT NULL COMMENT '目标邮箱',
  `code`        varchar(6)  NOT NULL COMMENT '6 位数字验证码',
  `expire_time` datetime    NOT NULL COMMENT '过期时间',
  `used`        tinyint     NOT NULL DEFAULT 0 COMMENT '0 未使用 / 1 已使用',
  `attempts`    int         NOT NULL DEFAULT 0 COMMENT '已输错次数',
  `create_time` datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_reset_email` (`email`),
  KEY `idx_reset_expire` (`expire_time`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '找回密码验证码表';

-- ----------------------------
-- 2. 商家入驻信息
-- ----------------------------
CREATE TABLE `merchant_info` (
  `merchant_id`     bigint       NOT NULL AUTO_INCREMENT COMMENT '商家ID',
  `user_id`         bigint       NOT NULL COMMENT '关联用户ID',
  `merchant_name`   varchar(100) NOT NULL COMMENT '店铺名称',
  `business_license` varchar(200) DEFAULT NULL COMMENT '营业执照图片地址',
  `contact_person`  varchar(20)  NOT NULL COMMENT '联系人',
  `contact_phone`   varchar(11)  NOT NULL COMMENT '联系电话',
  `address`         varchar(200) DEFAULT NULL COMMENT '店铺地址',
  `audit_status`    tinyint      NOT NULL DEFAULT 0 COMMENT '审核状态：0 待审核 / 1 通过 / 2 驳回',
  `reject_reason`   varchar(500) DEFAULT NULL COMMENT '驳回原因',
  `create_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`     datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`merchant_id`) USING BTREE,
  KEY `fk_merchant_user` (`user_id`),
  KEY `idx_audit_status` (`audit_status`),
  CONSTRAINT `fk_merchant_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '商家信息表';

-- ----------------------------
-- 3. 商品分类（parent_id = 0 为一级分类）
-- ----------------------------
CREATE TABLE `product_category` (
  `category_id`   bigint      NOT NULL AUTO_INCREMENT,
  `parent_id`     bigint      NOT NULL DEFAULT 0 COMMENT '父分类ID，0 表示一级分类',
  `category_name` varchar(50) NOT NULL COMMENT '分类名称',
  `sort`          int         NOT NULL DEFAULT 0 COMMENT '排序，越小越靠前',
  `status`        tinyint     NOT NULL DEFAULT 1 COMMENT '1 启用 / 0 禁用',
  `create_time`   datetime    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`category_id`) USING BTREE,
  KEY `idx_parent_id` (`parent_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '商品分类表';

-- ----------------------------
-- 4. 商品
-- ----------------------------
CREATE TABLE `product_info` (
  `product_id`   bigint        NOT NULL AUTO_INCREMENT,
  `product_name` varchar(100)  NOT NULL COMMENT '商品名称',
  `category_id`  bigint        NOT NULL COMMENT '分类ID',
  `merchant_id`  bigint        NOT NULL COMMENT '商家ID',
  `price`        decimal(10,2) NOT NULL COMMENT '售价',
  `stock`        int           NOT NULL COMMENT '库存',
  `cover_img`    varchar(200)  NOT NULL COMMENT '主图',
  `detail`       text          COMMENT '详情描述',
  `status`       tinyint       NOT NULL DEFAULT 1 COMMENT '0 下架 / 1 待审核 / 2 已上架',
  `create_time`  datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`  datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`product_id`) USING BTREE,
  KEY `fk_product_category` (`category_id`),
  KEY `fk_product_merchant` (`merchant_id`),
  KEY `idx_status` (`status`),
  CONSTRAINT `fk_product_category` FOREIGN KEY (`category_id`) REFERENCES `product_category` (`category_id`),
  CONSTRAINT `fk_product_merchant` FOREIGN KEY (`merchant_id`) REFERENCES `merchant_info` (`merchant_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '商品表';

-- ----------------------------
-- 5. 商品图片
-- ----------------------------
CREATE TABLE `product_image` (
  `image_id`    bigint       NOT NULL AUTO_INCREMENT,
  `product_id`  bigint       NOT NULL,
  `image_url`   varchar(200) NOT NULL,
  `sort`        int          NOT NULL DEFAULT 0,
  `create_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`image_id`) USING BTREE,
  KEY `fk_image_product` (`product_id`),
  CONSTRAINT `fk_image_product` FOREIGN KEY (`product_id`) REFERENCES `product_info` (`product_id`) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '商品图片表';

-- ----------------------------
-- 6. 订单（按商家拆单，一个订单只含一个店铺的商品）
-- ----------------------------
CREATE TABLE `order_info` (
  `order_id`         varchar(32)   NOT NULL COMMENT '订单号',
  `user_id`          bigint        NOT NULL,
  `total_amount`     decimal(10,2) NOT NULL COMMENT '商品总额',
  `pay_amount`       decimal(10,2) NOT NULL COMMENT '实付金额',
  `pay_type`         varchar(20)   DEFAULT NULL COMMENT 'alipay / wechat',
  `status`           tinyint       NOT NULL DEFAULT 0 COMMENT '0 待支付/1 待发货/2 待收货/3 已完成/4 已取消',
  `receiver_name`    varchar(20)   NOT NULL,
  `receiver_phone`   varchar(11)   NOT NULL,
  `receiver_address` varchar(200)  NOT NULL,
  `create_time`      datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`      datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `pay_no`           varchar(64)   DEFAULT NULL COMMENT '支付流水号',
  `pay_time`         datetime      DEFAULT NULL,
  `logistics_no`     varchar(50)   DEFAULT NULL COMMENT '物流单号',
  PRIMARY KEY (`order_id`) USING BTREE,
  KEY `idx_order_user` (`user_id`),
  KEY `idx_order_status` (`status`),
  KEY `idx_order_create_time` (`create_time`),
  CONSTRAINT `fk_order_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '订单表';

-- ----------------------------
-- 7. 订单明细（保存下单时的商品快照）
-- ----------------------------
CREATE TABLE `order_item` (
  `item_id`      bigint        NOT NULL AUTO_INCREMENT,
  `order_id`     varchar(32)   NOT NULL,
  `product_id`   bigint        NOT NULL,
  `product_name` varchar(100)  NOT NULL,
  `product_img`  varchar(200)  NOT NULL,
  `price`        decimal(10,2) NOT NULL,
  `quantity`     int           NOT NULL,
  `total_price`  decimal(10,2) NOT NULL,
  `create_time`  datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`item_id`) USING BTREE,
  KEY `fk_item_order` (`order_id`),
  KEY `fk_item_product` (`product_id`),
  CONSTRAINT `fk_item_order` FOREIGN KEY (`order_id`) REFERENCES `order_info` (`order_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_item_product` FOREIGN KEY (`product_id`) REFERENCES `product_info` (`product_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '订单明细表';

-- ----------------------------
-- 8. 支付流水
-- ----------------------------
CREATE TABLE `payment_record` (
  `record_id`  bigint        NOT NULL AUTO_INCREMENT,
  `order_id`   varchar(32)   NOT NULL,
  `pay_no`     varchar(64)   NOT NULL,
  `pay_amount` decimal(10,2) NOT NULL,
  `pay_type`   varchar(20)   NOT NULL,
  `pay_time`   datetime      NOT NULL,
  `create_time` datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`record_id`) USING BTREE,
  UNIQUE KEY `idx_pay_no` (`pay_no`),
  KEY `fk_payment_order` (`order_id`),
  CONSTRAINT `fk_payment_order` FOREIGN KEY (`order_id`) REFERENCES `order_info` (`order_id`) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '支付流水表';

-- ----------------------------
-- 9. 退款申请
-- ----------------------------
CREATE TABLE `refund_apply` (
  `apply_id`             bigint        NOT NULL AUTO_INCREMENT,
  `order_id`             varchar(32)   NOT NULL,
  `user_id`              bigint        NOT NULL,
  `refund_amount`        decimal(10,2) NOT NULL,
  `reason`               varchar(200)  NOT NULL,
  `reject_reason`        varchar(200)  DEFAULT NULL,
  `status`               tinyint       NOT NULL DEFAULT 0 COMMENT '0 待审核 / 1 已通过 / 2 已驳回',
  `merchant_audit_status` tinyint      NOT NULL DEFAULT 0 COMMENT '商家审核：0 待审 / 1 同意 / 2 拒绝',
  `admin_audit_status`    tinyint      NOT NULL DEFAULT 0 COMMENT '管理员审核：0 待审 / 1 同意 / 2 驳回',
  `create_time`          datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`          datetime      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`apply_id`) USING BTREE,
  KEY `fk_refund_order` (`order_id`),
  KEY `fk_refund_user` (`user_id`),
  KEY `idx_refund_status` (`status`),
  CONSTRAINT `fk_refund_order` FOREIGN KEY (`order_id`) REFERENCES `order_info` (`order_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_refund_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '退款申请表';

-- ----------------------------
-- 10. 购物车
-- ----------------------------
CREATE TABLE `shopping_cart` (
  `cart_id`     bigint   NOT NULL AUTO_INCREMENT,
  `user_id`     bigint   NOT NULL,
  `product_id`  bigint   NOT NULL,
  `quantity`    int      NOT NULL DEFAULT 1,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`cart_id`) USING BTREE,
  UNIQUE KEY `idx_user_product` (`user_id`, `product_id`),
  KEY `fk_cart_product` (`product_id`),
  CONSTRAINT `fk_cart_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_cart_product` FOREIGN KEY (`product_id`) REFERENCES `product_info` (`product_id`) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '购物车表';

-- ----------------------------
-- 11. 收货地址
-- ----------------------------
CREATE TABLE `user_address` (
  `address_id`       bigint       NOT NULL AUTO_INCREMENT,
  `user_id`          bigint       NOT NULL,
  `receiver_name`    varchar(20)  NOT NULL,
  `receiver_phone`   varchar(11)  NOT NULL,
  `receiver_address` varchar(200) NOT NULL,
  `is_default`       tinyint      NOT NULL DEFAULT 0 COMMENT '1 默认 / 0 普通',
  `create_time`      datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time`      datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`address_id`) USING BTREE,
  KEY `fk_address_user` (`user_id`),
  CONSTRAINT `fk_address_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE CASCADE
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '收货地址表';

-- ----------------------------
-- 12. 收藏
-- ----------------------------
CREATE TABLE `user_favorite` (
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
