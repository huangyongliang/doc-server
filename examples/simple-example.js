// 简单的动态JS代码示例
// 这个文件展示了如何在动态JS渲染器中使用各种功能

// 创建标题
const title = document.createElement('h2');
title.textContent = '动态JS渲染器示例';
title.style.color = '#409eff';
title.style.textAlign = 'center';
title.style.marginBottom = '20px';
document.appendChild(title);

// 创建表格
const table = document.createElement('table');
table.style.width = '100%';
table.style.borderCollapse = 'collapse';

const data = [
  ['姓名', '年龄', '职业'],
  ['张三', '25', '工程师'],
  ['李四', '30', '设计师'],
  ['王五', '28', '产品经理']
];

data.forEach((row, rowIndex) => {
  const tr = document.createElement('tr');
  row.forEach((cell, cellIndex) => {
    const td = document.createElement(rowIndex === 0 ? 'th' : 'td');
    td.textContent = cell;
    td.style.border = '1px solid #dcdfe6';
    td.style.padding = '12px';
    td.style.textAlign = 'center';
    if (rowIndex === 0) {
      td.style.backgroundColor = '#f5f7fa';
      td.style.fontWeight = 'bold';
    }
    tr.appendChild(td);
  });
  table.appendChild(tr);
});

document.appendChild(table);

// 显示成功消息
console.log('JS代码执行成功！');
