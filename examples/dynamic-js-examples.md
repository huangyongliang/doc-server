# 动态JS代码示例

本文档提供了一些示例代码，展示如何在动态JS渲染器中使用各种功能。

## 基础HTML渲染

```javascript
// 创建简单的HTML元素
const div = document.createElement('div');
div.innerHTML = '<h2>欢迎使用动态JS渲染器</h2>';
div.style.color = '#409eff';
div.style.textAlign = 'center';
div.style.padding = '20px';
document.appendChild(div);

// 创建表格
const table = document.createElement('table');
table.style.width = '100%';
table.style.borderCollapse = 'collapse';
table.style.marginTop = '20px';

const headers = ['姓名', '年龄', '职业'];
const data = [
  ['张三', '25', '工程师'],
  ['李四', '30', '设计师'],
  ['王五', '28', '产品经理']
];

// 创建表头
const thead = document.createElement('thead');
const headerRow = document.createElement('tr');
headers.forEach(header => {
  const th = document.createElement('th');
  th.textContent = header;
  th.style.border = '1px solid #dcdfe6';
  th.style.padding = '12px';
  th.style.backgroundColor = '#f5f7fa';
  headerRow.appendChild(th);
});
thead.appendChild(headerRow);
table.appendChild(thead);

// 创建数据行
const tbody = document.createElement('tbody');
data.forEach(row => {
  const tr = document.createElement('tr');
  row.forEach(cell => {
    const td = document.createElement('td');
    td.textContent = cell;
    td.style.border = '1px solid #dcdfe6';
    td.style.padding = '12px';
    td.style.textAlign = 'center';
    tr.appendChild(td);
  });
  tbody.appendChild(tr);
});
table.appendChild(tbody);

document.appendChild(table);
```

## 图表渲染

```javascript
// 创建简单的柱状图
const chartContainer = document.createElement('div');
chartContainer.style.marginTop = '20px';

const chartTitle = document.createElement('h3');
chartTitle.textContent = '销售数据统计';
chartTitle.style.textAlign = 'center';
chartTitle.style.color = '#303133';
chartContainer.appendChild(chartTitle);

const chartData = [
  { month: '1月', sales: 120 },
  { month: '2月', sales: 150 },
  { month: '3月', sales: 180 },
  { month: '4月', sales: 200 },
  { month: '5月', sales: 160 },
  { month: '6月', sales: 220 }
];

const maxSales = Math.max(...chartData.map(item => item.sales));

chartData.forEach(item => {
  const barContainer = document.createElement('div');
  barContainer.style.display = 'flex';
  barContainer.style.alignItems = 'center';
  barContainer.style.marginBottom = '10px';
  
  const label = document.createElement('div');
  label.textContent = item.month;
  label.style.width = '40px';
  label.style.fontSize = '12px';
  label.style.color = '#606266';
  
  const bar = document.createElement('div');
  bar.style.width = '200px';
  bar.style.height = '20px';
  bar.style.backgroundColor = '#409eff';
  bar.style.marginLeft = '10px';
  bar.style.borderRadius = '2px';
  bar.style.position = 'relative';
  
  // 设置柱状图宽度
  const width = (item.sales / maxSales) * 100;
  bar.style.width = width + '%';
  
  const value = document.createElement('span');
  value.textContent = item.sales;
  value.style.position = 'absolute';
  value.style.right = '-30px';
  value.style.fontSize = '12px';
  value.style.color = '#303133';
  bar.appendChild(value);
  
  barContainer.appendChild(label);
  barContainer.appendChild(bar);
  chartContainer.appendChild(barContainer);
});

document.appendChild(chartContainer);
```

## 交互式组件

```javascript
// 创建交互式表单
const formContainer = document.createElement('div');
formContainer.style.marginTop = '20px';
formContainer.style.padding = '20px';
formContainer.style.border = '1px solid #dcdfe6';
formContainer.style.borderRadius = '4px';
formContainer.style.backgroundColor = '#fafafa';

const formTitle = document.createElement('h3');
formTitle.textContent = '用户信息表单';
formTitle.style.marginTop = '0';
formTitle.style.color = '#303133';
formContainer.appendChild(formTitle);

// 姓名输入框
const nameLabel = document.createElement('label');
nameLabel.textContent = '姓名:';
nameLabel.style.display = 'block';
nameLabel.style.marginBottom = '5px';
nameLabel.style.fontWeight = 'bold';
nameLabel.style.color = '#606266';

const nameInput = document.createElement('input');
nameInput.type = 'text';
nameInput.placeholder = '请输入姓名';
nameInput.style.width = '100%';
nameInput.style.padding = '8px';
nameInput.style.border = '1px solid #dcdfe6';
nameInput.style.borderRadius = '4px';
nameInput.style.marginBottom = '15px';

// 年龄输入框
const ageLabel = document.createElement('label');
ageLabel.textContent = '年龄:';
ageLabel.style.display = 'block';
ageLabel.style.marginBottom = '5px';
ageLabel.style.fontWeight = 'bold';
ageLabel.style.color = '#606266';

const ageInput = document.createElement('input');
ageInput.type = 'number';
ageInput.placeholder = '请输入年龄';
ageInput.style.width = '100%';
ageInput.style.padding = '8px';
ageInput.style.border = '1px solid #dcdfe6';
ageInput.style.borderRadius = '4px';
ageInput.style.marginBottom = '15px';

// 提交按钮
const submitBtn = document.createElement('button');
submitBtn.textContent = '提交';
submitBtn.style.backgroundColor = '#409eff';
submitBtn.style.color = 'white';
submitBtn.style.border = 'none';
submitBtn.style.padding = '10px 20px';
submitBtn.style.borderRadius = '4px';
submitBtn.style.cursor = 'pointer';

// 结果显示区域
const resultDiv = document.createElement('div');
resultDiv.style.marginTop = '15px';
resultDiv.style.padding = '10px';
resultDiv.style.backgroundColor = 'white';
resultDiv.style.border = '1px solid #dcdfe6';
resultDiv.style.borderRadius = '4px';
resultDiv.style.display = 'none';

// 添加事件监听器
submitBtn.addEventListener('click', () => {
  const name = nameInput.value.trim();
  const age = ageInput.value.trim();
  
  if (!name || !age) {
    resultDiv.style.display = 'block';
    resultDiv.style.backgroundColor = '#fef0f0';
    resultDiv.style.borderColor = '#fbc4c4';
    resultDiv.style.color = '#f56c6c';
    resultDiv.textContent = '请填写完整信息';
    return;
  }
  
  resultDiv.style.display = 'block';
  resultDiv.style.backgroundColor = '#f0f9ff';
  resultDiv.style.borderColor = '#b3d8ff';
  resultDiv.style.color = '#409eff';
  resultDiv.innerHTML = `
    <strong>提交成功!</strong><br>
    姓名: ${name}<br>
    年龄: ${age}
  `;
});

// 组装表单
formContainer.appendChild(nameLabel);
formContainer.appendChild(nameInput);
formContainer.appendChild(ageLabel);
formContainer.appendChild(ageInput);
formContainer.appendChild(submitBtn);
formContainer.appendChild(resultDiv);

document.appendChild(formContainer);
```

## 数据可视化

```javascript
// 创建饼图
const pieContainer = document.createElement('div');
pieContainer.style.marginTop = '20px';
pieContainer.style.textAlign = 'center';

const pieTitle = document.createElement('h3');
pieTitle.textContent = '市场份额分布';
pieTitle.style.color = '#303133';
pieContainer.appendChild(pieTitle);

const pieData = [
  { name: '产品A', value: 35, color: '#409eff' },
  { name: '产品B', value: 25, color: '#67c23a' },
  { name: '产品C', value: 20, color: '#e6a23c' },
  { name: '产品D', value: 20, color: '#f56c6c' }
];

const total = pieData.reduce((sum, item) => sum + item.value, 0);

// 创建SVG饼图
const svg = document.createElementNS('http://www.w3.org/2000/svg', 'svg');
svg.setAttribute('width', '300');
svg.setAttribute('height', '300');
svg.style.margin = '20px auto';

let currentAngle = 0;
pieData.forEach(item => {
  const angle = (item.value / total) * 360;
  const radius = 100;
  const centerX = 150;
  const centerY = 150;
  
  // 计算弧线路径
  const startAngle = currentAngle * Math.PI / 180;
  const endAngle = (currentAngle + angle) * Math.PI / 180;
  
  const x1 = centerX + radius * Math.cos(startAngle);
  const y1 = centerY + radius * Math.sin(startAngle);
  const x2 = centerX + radius * Math.cos(endAngle);
  const y2 = centerY + radius * Math.sin(endAngle);
  
  const largeArcFlag = angle > 180 ? 1 : 0;
  
  const path = document.createElementNS('http://www.w3.org/2000/svg', 'path');
  path.setAttribute('d', `
    M ${centerX} ${centerY}
    L ${x1} ${y1}
    A ${radius} ${radius} 0 ${largeArcFlag} 1 ${x2} ${y2}
    Z
  `);
  path.setAttribute('fill', item.color);
  path.setAttribute('stroke', 'white');
  path.setAttribute('stroke-width', '2');
  
  svg.appendChild(path);
  
  // 添加标签
  const labelAngle = (currentAngle + angle / 2) * Math.PI / 180;
  const labelRadius = radius + 30;
  const labelX = centerX + labelRadius * Math.cos(labelAngle);
  const labelY = centerY + labelRadius * Math.sin(labelAngle);
  
  const text = document.createElementNS('http://www.w3.org/2000/svg', 'text');
  text.setAttribute('x', labelX);
  text.setAttribute('y', labelY);
  text.setAttribute('text-anchor', 'middle');
  text.setAttribute('dominant-baseline', 'middle');
  text.setAttribute('font-size', '12');
  text.setAttribute('fill', '#303133');
  text.textContent = `${item.name}\n${item.value}%`;
  
  svg.appendChild(text);
  
  currentAngle += angle;
});

pieContainer.appendChild(svg);

// 添加图例
const legend = document.createElement('div');
legend.style.marginTop = '20px';
legend.style.display = 'flex';
legend.style.justifyContent = 'center';
legend.style.flexWrap = 'wrap';
legend.style.gap = '15px';

pieData.forEach(item => {
  const legendItem = document.createElement('div');
  legendItem.style.display = 'flex';
  legendItem.style.alignItems = 'center';
  legendItem.style.gap = '5px';
  
  const colorBox = document.createElement('div');
  colorBox.style.width = '16px';
  colorBox.style.height = '16px';
  colorBox.style.backgroundColor = item.color;
  colorBox.style.borderRadius = '2px';
  
  const label = document.createElement('span');
  label.textContent = `${item.name}: ${item.value}%`;
  label.style.fontSize = '14px';
  label.style.color = '#606266';
  
  legendItem.appendChild(colorBox);
  legendItem.appendChild(label);
  legend.appendChild(legendItem);
});

pieContainer.appendChild(legend);
document.appendChild(pieContainer);
```

## 注意事项

1. **安全性**: 所有代码都在沙箱环境中执行，无法访问全局window对象
2. **DOM操作**: 只能操作传入的document对象，不能影响页面其他部分
3. **性能**: 复杂的JS代码可能影响渲染性能，建议优化代码逻辑
4. **兼容性**: 确保代码兼容现代浏览器标准

## 最佳实践

1. **错误处理**: 使用try-catch包装可能出错的代码
2. **性能优化**: 避免频繁的DOM操作，批量更新元素
3. **代码结构**: 保持代码清晰可读，添加适当的注释
4. **响应式设计**: 考虑不同屏幕尺寸的显示效果


