-- 修复数据库字符编码问题
-- 删除旧数据库并重新创建

DROP DATABASE IF EXISTS yudada;
DROP DATABASE IF EXISTS my_app;

-- 创建数据库并指定字符集
CREATE DATABASE my_app DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 切换库
USE my_app;
