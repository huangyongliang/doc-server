-- 测试数据脚本
-- 用于快速创建测试用的模板、模块和元素

-- 1. 创建测试用的报告元素
INSERT INTO report_elements (element_id, type, text, description, created_time, updated_time) VALUES 
('ELEMENT_001', 'text', 'const title = document.createElement("h2"); title.textContent = "测试标题"; title.style.color = "#409eff"; document.appendChild(title);', '测试文本元素', NOW(), NOW()),
('ELEMENT_002', 'chart', 'const chart = document.createElement("div"); chart.innerHTML = "<div style=\"background: #f0f9ff; padding: 20px; border-radius: 8px;\">图表元素 - 这里可以渲染图表</div>"; document.appendChild(chart);', '测试图表元素', NOW(), NOW()),
('ELEMENT_003', 'table', 'const table = document.createElement("table"); table.innerHTML = "<tr><th>列1</th><th>列2</th></tr><tr><td>数据1</td><td>数据2</td></tr>"; table.style.borderCollapse = "collapse"; table.style.width = "100%"; document.appendChild(table);', '测试表格元素', NOW(), NOW());

-- 2. 创建测试用的报告模块
INSERT INTO report_modules (module_id, name, description, element_order, status, created_time, updated_time) VALUES 
('MODULE_001', '基础信息模块', '显示基础信息', 1, 'active', NOW(), NOW()),
('MODULE_002', '数据展示模块', '展示各种数据', 2, 'active', NOW(), NOW()),
('MODULE_003', '汇总模块', '数据汇总信息', 3, 'active', NOW(), NOW());

-- 3. 创建测试用的报告模板
INSERT INTO report_templates (template_id, name, description, version, module_order, status, created_time, updated_time) VALUES 
('TEMPLATE_001', '标准报告模板', '通用的标准报告模板', '1.0.0', 1, 'active', NOW(), NOW()),
('TEMPLATE_002', '详细报告模板', '包含详细信息的报告模板', '1.0.0', 1, 'active', NOW(), NOW());

-- 4. 关联模块和元素 (使用子查询获取正确的ID)
INSERT INTO module_elements (module_id, element_id) 
SELECT m.id, e.id 
FROM report_modules m, report_elements e 
WHERE m.module_id = 'MODULE_001' AND e.element_id = 'ELEMENT_001';

INSERT INTO module_elements (module_id, element_id) 
SELECT m.id, e.id 
FROM report_modules m, report_elements e 
WHERE m.module_id = 'MODULE_001' AND e.element_id = 'ELEMENT_002';

INSERT INTO module_elements (module_id, element_id) 
SELECT m.id, e.id 
FROM report_modules m, report_elements e 
WHERE m.module_id = 'MODULE_002' AND e.element_id = 'ELEMENT_003';

-- 5. 关联模板和模块 (使用子查询获取正确的ID)
INSERT INTO template_modules (template_id, module_id) 
SELECT t.id, m.id 
FROM report_templates t, report_modules m 
WHERE t.template_id = 'TEMPLATE_001' AND m.module_id = 'MODULE_001';

INSERT INTO template_modules (template_id, module_id) 
SELECT t.id, m.id 
FROM report_templates t, report_modules m 
WHERE t.template_id = 'TEMPLATE_001' AND m.module_id = 'MODULE_002';

INSERT INTO template_modules (template_id, module_id) 
SELECT t.id, m.id 
FROM report_templates t, report_modules m 
WHERE t.template_id = 'TEMPLATE_002' AND m.module_id = 'MODULE_001';

INSERT INTO template_modules (template_id, module_id) 
SELECT t.id, m.id 
FROM report_templates t, report_modules m 
WHERE t.template_id = 'TEMPLATE_002' AND m.module_id = 'MODULE_003';

-- 6. 创建测试用的报告 (使用子查询获取正确的template_id)
INSERT INTO reports (report_id, name, description, template_id, status, created_time, updated_time) 
SELECT 'REPORT_001', '测试报告1', '这是一个测试报告', t.id, 'active', NOW(), NOW()
FROM report_templates t WHERE t.template_id = 'TEMPLATE_001';

INSERT INTO reports (report_id, name, description, template_id, status, created_time, updated_time) 
SELECT 'REPORT_002', '测试报告2', '这是另一个测试报告', t.id, 'active', NOW(), NOW()
FROM report_templates t WHERE t.template_id = 'TEMPLATE_002';
