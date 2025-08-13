# Doc Server - 文档服务器

基于Spring Boot + JPA + MySQL的文档管理系统。

## 技术栈

- **后端框架**: Spring Boot 3.5.4
- **数据库**: MySQL 8.0+
- **ORM框架**: Spring Data JPA + Hibernate
- **构建工具**: Maven
- **Java版本**: 17

## 功能特性

- 文档的增删改查
- 按标题、作者、关键词搜索文档
- 文档状态管理
- RESTful API接口
- 自动创建和更新时间戳

## 快速开始

### 1. 环境要求

- JDK 17+
- MySQL 8.0+
- Maven 3.6+

### 2. 数据库配置

1. 创建MySQL数据库：
```sql
CREATE DATABASE doc_server CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. 修改 `src/main/resources/application.properties` 中的数据库连接信息：
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/doc_server?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### 3. 运行项目

1. 克隆项目到本地
2. 在项目根目录执行：
```bash
mvn spring-boot:run
```

3. 项目将在 `http://localhost:8989` 启动

### 4. API接口

#### 文档管理接口

- `POST /api/documents` - 创建文档
- `GET /api/documents` - 获取所有文档
- `GET /api/documents/{id}` - 根据ID获取文档
- `PUT /api/documents/{id}` - 更新文档
- `DELETE /api/documents/{id}` - 删除文档

#### 搜索接口

- `GET /api/documents/search/title?title=关键词` - 按标题搜索
- `GET /api/documents/search/author?author=作者名` - 按作者搜索
- `GET /api/documents/search/keyword?keyword=关键词` - 按关键词搜索
- `GET /api/documents/recent` - 获取最近创建的文档
- `GET /api/documents/status/{status}` - 按状态查找文档

### 5. 示例请求

#### 创建文档
```bash
curl -X POST http://localhost:8989/api/documents \
  -H "Content-Type: application/json" \
  -d '{
    "title": "测试文档",
    "content": "这是一个测试文档的内容",
    "author": "测试用户",
    "filePath": "/docs/test.pdf",
    "status": "ACTIVE"
  }'
```

#### 获取所有文档
```bash
curl http://localhost:8989/api/documents
```

## 项目结构

```
src/main/java/com/ncb/docserver/
├── DocServerApplication.java    # 主启动类
├── controller/                  # 控制器层
│   └── DocumentController.java
├── service/                     # 服务层
│   └── DocumentService.java
├── repository/                  # 数据访问层
│   └── DocumentRepository.java
└── entity/                      # 实体类
    └── Document.java
```

## 数据库表结构

JPA会自动创建 `documents` 表，包含以下字段：

- `id`: 主键，自增
- `title`: 文档标题
- `content`: 文档内容
- `author`: 作者
- `created_time`: 创建时间
- `updated_time`: 更新时间
- `file_path`: 文件路径
- `status`: 文档状态

## 配置说明

### JPA配置

- `spring.jpa.hibernate.ddl-auto=update`: 自动更新表结构
- `spring.jpa.show-sql=true`: 显示SQL语句
- `spring.jpa.properties.hibernate.format_sql=true`: 格式化SQL输出

### 数据库连接配置

- 支持UTF-8编码
- 配置了时区为Asia/Shanghai
- 支持SSL连接

## 开发说明

### 添加新的实体

1. 在 `entity` 包下创建新的实体类
2. 使用JPA注解配置表结构
3. 创建对应的Repository接口
4. 实现Service层业务逻辑
5. 添加Controller层API接口

### 事务管理

- 查询方法使用 `@Transactional(readOnly = true)`
- 修改方法使用 `@Transactional`

## 注意事项

1. 首次运行时会自动创建数据库表
2. 确保MySQL服务已启动
3. 检查数据库连接配置是否正确
4. 建议在生产环境中修改默认的数据库密码

## 许可证

本项目采用开源许可证。
