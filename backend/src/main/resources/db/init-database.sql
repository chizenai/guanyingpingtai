-- 创建数据库
CREATE DATABASE IF NOT EXISTS bilibili_db 
  CHARACTER SET utf8mb4 
  COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE bilibili_db;

-- 创建用户（如果需要，可以修改密码）
-- 注意：如果 MySQL root 密码不是 'root'，请在 application.yml 中修改

-- 授权（如果需要）
-- GRANT ALL PRIVILEGES ON bilibili_db.* TO 'root'@'localhost';
-- FLUSH PRIVILEGES;

SELECT '数据库 bilibili_db 创建成功!' AS message;
