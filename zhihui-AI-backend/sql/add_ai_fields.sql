-- 为用户表添加AI相关字段
ALTER TABLE `zh_user` ADD COLUMN `api_key` varchar(512) DEFAULT NULL COMMENT '用户自己的智谱AI API Key' AFTER `userRole`;
ALTER TABLE `zh_user` ADD COLUMN `remain_quota` int DEFAULT 10 COMMENT '剩余AI调用次数' AFTER `api_key`;

-- 为新用户设置默认额度（可选，新注册用户默认10次）
-- 已有用户也可以设置初始额度
UPDATE `zh_user` SET `remain_quota` = 10 WHERE `remain_quota` IS NULL;
