-- 创建数据库
CREATE DATABASE IF NOT EXISTS doc_server CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE doc_server;

-- 创建文档表（如果使用JPA自动创建表，这个脚本是可选的）
-- 表结构将由JPA自动生成，但您也可以手动创建

-- 示例数据插入（可选）
-- INSERT INTO documents (title, content, author, created_time, updated_time, file_path, status) 
-- VALUES 
-- ('示例文档1', '这是一个示例文档的内容', '张三', NOW(), NOW(), '/docs/example1.pdf', 'ACTIVE'),
-- ('示例文档2', '这是另一个示例文档的内容', '李四', NOW(), NOW(), '/docs/example2.pdf', 'ACTIVE'),
-- ('技术规范', '项目技术规范文档', '王五', NOW(), NOW(), '/docs/spec.pdf', 'DRAFT');

-- 查看表结构
-- DESCRIBE documents;
