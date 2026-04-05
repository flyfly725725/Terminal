# Terminal 博客系统

## 项目简介

Terminal 是一款由 Spring Boot + Vue 3.2 + Vite 4.3 开发的前后端分离博客系统，提供了完整的博客管理功能。

### 主要特性

- **前后端分离**：采用 Spring Boot 后端 + Vue 前端架构
- **完整的管理后台**：文章、分类、标签、知识库等管理功能
- **JWT 认证**：安全的用户认证和授权机制
- **全文检索**：基于 Lucene 实现的文章搜索功能
- **Markdown 支持**：支持 Markdown 文章编辑和渲染
- **文件管理**：集成 MinIO 对象存储
- **AI 集成**：集成 DeepSeek API 提供智能摘要生成
- **数据统计**：文章访问量统计和仪表盘

## 技术栈

### 后端技术
- **Spring Boot 2.7.18**：基础框架
- **MyBatis Plus**：ORM 框架
- **MySQL 8.0**：数据库
- **Spring Security**：安全框架
- **JWT**：认证机制
- **Lucene 8.11.1**：全文检索
- **MinIO**：对象存储
- **Knife4j**：API 文档
- **OkHttp**：HTTP 客户端
- **Lombok**：简化代码

### 前端技术
- **Vue 3.2**：前端框架
- **Vite 4.3**：构建工具
- **Element Plus**：UI 组件库
- **Axios**：HTTP 客户端
- **Vue Router**：路由管理
- **Pinia**：状态管理

## 项目结构

```
terminal-service/
├── terminal-module-admin/       # 管理后台模块
├── terminal-module-common/      # 通用模块
├── terminal-module-jwt/         # JWT 认证模块
├── terminal-module-search/      # 搜索模块
├── terminal-web/                # 前端展示模块
├── pom.xml                      # 父项目 POM
└── README.md                    # 项目说明文档
```

### 核心模块说明

#### terminal-module-common
- **domain**：实体类、Mapper、DTO
- **enums**：枚举类
- **exception**：异常处理
- **utils**：工具类
- **config**：通用配置
- **aspect**：AOP 切面

#### terminal-module-admin
- **controller**：管理后台接口
- **service**：业务逻辑
- **event**：事件处理
- **schedule**：定时任务
- **config**：管理后台配置
- **utils**：管理后台工具类

#### terminal-module-jwt
- **filter**：认证过滤器
- **config**：JWT 配置
- **service**：用户认证服务
- **utils**：JWT 工具类

#### terminal-module-search
- **index**：索引管理
- **config**：搜索配置
- **runner**：初始化索引

#### terminal-web
- **controller**：前端接口
- **service**：前端业务逻辑
- **markdown**：Markdown 渲染
- **config**：前端配置

## 快速开始

### 环境要求
- JDK 17+
- MySQL 8.0+
- Maven 3.6+
- Node.js 16+

### 后端启动

1. **克隆项目**
   ```bash
   git clone <repository-url>
   cd terminal-service
   ```

2. **配置数据库**
   - 创建数据库 `template_data`
   - 修改 `terminal-web/src/main/resources/application-dev.yml` 中的数据库连接信息

3. **编译项目**
   ```bash
   mvn clean install
   ```

4. **启动项目**
   ```bash
   cd terminal-web
   mvn spring-boot:run
   ```

### 前端启动

1. **进入前端目录**
   ```bash
   cd terminal-frontend
   ```

2. **安装依赖**
   ```bash
   npm install
   ```

3. **启动开发服务器**
   ```bash
   npm run dev
   ```

## 核心功能

### 后台管理
- **文章管理**：发布、编辑、删除文章，支持 Markdown 编辑
- **分类管理**：创建、编辑、删除分类
- **标签管理**：创建、编辑、删除标签
- **知识库管理**：创建、编辑、删除知识库文章
- **文件管理**：上传、管理文件
- **系统设置**：配置博客基本信息
- **数据统计**：查看文章访问量、用户活跃度等统计数据

### 前端展示
- **文章列表**：分页展示文章，支持按分类、标签筛选
- **文章详情**：展示文章内容，支持 Markdown 渲染
- **分类页面**：按分类展示文章
- **标签页面**：按标签展示文章
- **归档页面**：按时间归档文章
- **搜索功能**：全文检索文章
- **知识库**：展示知识库文章，支持目录导航
- **个人中心**：用户登录、注册

## 配置说明

### 核心配置文件
- **application.yml**：默认配置
- **application-dev.yml**：开发环境配置
- **application-prod.yml**：生产环境配置

## API 文档

项目集成了 Knife4j 作为 API 文档工具，启动项目后可以访问：

- **管理后台 API**：http://localhost:8881/terminal/doc.html
- **前端 API**：http://localhost:8881/terminal/web/doc.html

## 部署说明

### 生产环境部署

1. **编译项目**
   ```bash
   mvn clean package -DskipTests
   ```

2. **部署后端**
   - 将 `terminal-web/target/terminal-web-0.0.1-SNAPSHOT.jar` 上传到服务器
   - 配置 `application-prod.yml` 中的生产环境参数
   - 启动服务：`java -jar terminal-web-0.0.1-SNAPSHOT.jar`

3. **部署前端**
   ```bash
   npm run build
   ```
   - 将 `dist` 目录部署到 Nginx 或其他静态文件服务器

### Docker 部署

项目支持 Docker 部署，提供了 Dockerfile 和 docker-compose.yml 文件。

## 开发指南

### 代码规范
- 遵循 Java 编码规范
- 使用 Lombok 简化代码
- 采用分层架构：Controller → Service → Mapper
- 使用 MyBatis Plus 进行数据库操作
- 统一异常处理和响应格式

### 分支管理
- `master`：主分支，用于发布
- `develop`：开发分支，用于集成新功能
- `feature/*`：特性分支，用于开发新功能
- `bugfix/*`：修复分支，用于修复bug

### 提交规范
- `feat`：新功能
- `fix`：修复bug
- `docs`：文档更新
- `style`：代码风格
- `refactor`：代码重构
- `test`：测试
- `chore`：构建/依赖

## 常见问题

### 1. 启动失败
- 检查数据库连接是否正确
- 检查端口是否被占用
- 检查依赖是否完整

### 2. 上传文件失败
- 检查 MinIO 配置是否正确
- 检查网络连接
- 检查文件大小是否超过限制

### 3. 搜索功能不生效
- 检查 Lucene 索引目录是否存在
- 检查索引是否初始化

## 贡献

欢迎提交 Issue 和 Pull Request！

## 联系方式

- **Author**：By-Fly
- **Email**：flyfly725725@gmail.com、2323426000@qq.com
- **GitHub**：<repository-url>