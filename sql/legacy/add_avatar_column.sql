-- 添加用户头像字段到sys_user表
ALTER TABLE `sys_user` ADD COLUMN `avatar` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像URL' AFTER `phone`;