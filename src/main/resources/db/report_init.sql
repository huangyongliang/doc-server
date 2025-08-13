-- 报表系统数据库初始化脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS doc_server CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE doc_server;

-- 注意：以下表结构将由JPA自动生成，此脚本仅供参考

-- 1. 报表元素表 (report_elements)
-- 包含：id, element_id, type, text(JS代码), description, created_time, updated_time
-- 以及关联表：report_element_keys, report_element_getvalues

-- 2. 报表模块表 (report_modules)  
-- 包含：id, module_id, name, description, element_order, status, created_time, updated_time
-- 以及关联表：module_elements (多对多关系)

-- 3. 报表模板表 (report_templates)
-- 包含：id, template_id, name, description, version, module_order, status, created_time, updated_time
-- 以及关联表：template_modules (多对多关系)

-- 4. 报表表 (reports)
-- 包含：id, report_id, name, description, template_id, status, created_time, updated_time
-- 以及关联表：report_keys, report_getvalues

-- 示例数据插入（可选）
-- 这些数据可以在应用启动后通过API接口创建

-- 示例：创建报表元素
-- INSERT INTO report_elements (element_id, type, text, description, status, created_time, updated_time) 
-- VALUES 
-- ('ELEMENT_001', 'CHART', 'Chart.render({type: "bar", data: data})', '柱状图元素', 'ACTIVE', NOW(), NOW()),
-- ('ELEMENT_002', 'TABLE', 'Table.render({columns: columns, data: data})', '表格元素', 'ACTIVE', NOW(), NOW()),
-- ('ELEMENT_003', 'TEXT', 'Text.render({content: "动态文本内容"})', '文本元素', 'ACTIVE', NOW(), NOW());

-- 示例：创建报表模块
-- INSERT INTO report_modules (module_id, name, description, element_order, status, created_time, updated_time) 
-- VALUES 
-- ('MODULE_001', '数据概览模块', '显示关键数据指标', 1, 'ACTIVE', NOW(), NOW()),
-- ('MODULE_002', '图表展示模块', '展示各种图表', 2, 'ACTIVE', NOW(), NOW()),
-- ('MODULE_003', '详细数据模块', '显示详细数据表格', 3, 'ACTIVE', NOW(), NOW());

-- 示例：创建报表模板
-- INSERT INTO report_templates (template_id, name, description, version, module_order, status, created_time, updated_time) 
-- VALUES 
-- ('TEMPLATE_001', '销售报表模板', '标准销售数据报表模板', '1.0', 1, 'ACTIVE', NOW(), NOW()),
-- ('TEMPLATE_002', '财务报表模板', '标准财务报表模板', '1.0', 1, 'ACTIVE', NOW(), NOW());

-- 示例：创建报表
-- INSERT INTO reports (report_id, name, description, template_id, status, created_time, updated_time) 
-- VALUES 
-- ('REPORT_001', '2024年1月销售报表', '2024年1月销售数据报表', 1, 'ACTIVE', NOW(), NOW()),
-- ('REPORT_002', '2024年1月财务报表', '2024年1月财务数据报表', 2, 'ACTIVE', NOW(), NOW());

-- 查看表结构
-- SHOW TABLES;
-- DESCRIBE report_elements;
-- DESCRIBE report_modules;
-- DESCRIBE report_templates;
-- DESCRIBE reports;
