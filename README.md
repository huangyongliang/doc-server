# 文档服务器管理系统 - Vue3前端

基于Vue3构建的前端应用，用于管理报表和动态加载JS代码。

## 功能特性

### 1. 动态JS代码渲染器
- 支持动态加载和执行`reportElement.text`中的JavaScript代码
- 安全的沙箱执行环境，防止恶意代码执行
- 实时预览JS代码执行结果
- 错误处理和显示

### 2. 报表管理
- 报表的增删改查操作
- 支持按名称、状态等条件筛选
- 报表详情查看，包含动态JS渲染展示

### 3. 现代化UI
- 基于Element Plus组件库
- 响应式设计，支持移动端
- 直观的用户界面和交互体验

## 技术栈

- **前端框架**: Vue 3.3.4
- **构建工具**: Vite 4.4.9
- **UI组件库**: Element Plus 2.3.9
- **状态管理**: Pinia 2.1.6
- **路由管理**: Vue Router 4.2.4
- **HTTP客户端**: Axios 1.5.0
- **时间处理**: Day.js 1.11.9

## 项目结构

```
src/
├── api/                 # API接口
│   └── reports.js      # 报表相关API
├── components/          # 公共组件
│   └── DynamicJsRenderer.vue  # 动态JS渲染器
├── stores/             # 状态管理
│   └── reports.js      # 报表状态管理
├── views/              # 页面组件
│   ├── Home.vue        # 首页
│   ├── Reports.vue     # 报表管理
│   ├── Templates.vue   # 模板管理
│   ├── Modules.vue     # 模块管理
│   └── Elements.vue    # 元素管理
├── router/             # 路由配置
│   └── index.js
├── App.vue             # 根组件
└── main.js             # 应用入口
```

## 安装和运行

### 1. 安装依赖
```bash
npm install
```

### 2. 启动开发服务器
```bash
npm run dev
```

### 3. 构建生产版本
```bash
npm run build
```

### 4. 预览生产版本
```bash
npm run preview
```

## 配置说明

### 后端API配置
前端默认配置了代理，将`/api`请求转发到`http://localhost:8080`。
如需修改，请编辑`vite.config.js`文件中的proxy配置。

### 环境变量
可以在项目根目录创建`.env`文件来配置环境变量。

## 核心功能说明

### 动态JS渲染器 (DynamicJsRenderer.vue)
该组件是系统的核心功能，能够：

1. **安全执行**: 使用沙箱环境执行JS代码，限制危险操作
2. **实时预览**: 代码修改后立即显示执行结果
3. **错误处理**: 捕获并显示JS执行错误
4. **响应式更新**: 自动响应`reportElement`的变化

### 报表管理
- 支持完整的CRUD操作
- 集成动态JS渲染器展示报表内容
- 支持多种筛选和搜索功能

## 开发说明

### 添加新的API接口
在`src/api/`目录下创建对应的API文件，参考`reports.js`的结构。

### 添加新的状态管理
在`src/stores/`目录下创建Pinia store，参考`reports.js`的结构。

### 添加新的页面
1. 在`src/views/`目录下创建Vue组件
2. 在`src/router/index.js`中添加路由配置
3. 在`src/App.vue`中添加导航菜单项

## 注意事项

1. **安全性**: 动态JS执行使用了沙箱环境，但仍需注意代码安全性
2. **性能**: 大量JS代码执行可能影响性能，建议添加适当的缓存机制
3. **兼容性**: 确保后端API返回的数据结构与前端期望的一致

## 浏览器支持

- Chrome >= 87
- Firefox >= 78
- Safari >= 14
- Edge >= 88

## 许可证

MIT License
