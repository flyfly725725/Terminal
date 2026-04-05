# Terminal 博客系统

[Chinese](./README.md) | [English](./README_EN.md)

## 项目简介

Terminal 是一款基于 Spring Boot + Vue 3 构建的现代化前后端分离博客系统，支持文章管理、分类标签、知识库、文件上传等功能。

## 项目结构

```
terminal/
├── terminal-service/          # 后端服务 (Spring Boot)
│   ├── terminal-module-admin/     # 管理后台模块
│   ├── terminal-module-common/    # 通用模块
│   ├── terminal-module-jwt/       # JWT 认证模块
│   ├── terminal-module-search/    # 搜索模块
│   └── terminal-web/              # 前端 API 模块
└── terminal-web/              # 前端应用 (Vue 3)
```

## 技术栈

### 后端技术
- Spring Boot 2.7
- MyBatis Plus
- MySQL 8.0
- Spring Security
- JWT
- Lucene 8.11.1 (全文检索)
- MinIO (对象存储)
- Knife4j (API 文档)

### 前端技术
- Vue 3.2 + Composition API
- Vite 4.3
- Element Plus
- Tailwind CSS
- Pinia (状态管理)
- Vue Router

## 主要功能

### 后台管理
- 文章管理（支持 Markdown 编辑）
- 分类管理
- 标签管理
- 知识库管理
- 文件上传管理
- 博客设置
- 数据统计仪表盘

### 前端展示
- 文章列表与详情
- 分类/标签筛选
- 文章归档
- 全文搜索
- 知识库
- 响应式设计

## 环境要求

- JDK 17+
- MySQL 8.0+
- Maven 3.6+
- Node.js 16+
- MinIO (可选，用于文件存储)

## 快速开始

### 前端启动

```bash
cd terminal-web

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

### 访问地址

- 前台首页：http://localhost:5173
- 管理后台：http://localhost:5173/admin
- API 文档：http://localhost:8881/terminal/doc.html

## 配置说明

后端配置文件位于 `terminal-service/terminal-web/src/main/resources/`：
- `application.yml` - 默认配置
- `application-dev.yml` - 开发环境
- `application-prod.yml` - 生产环境

需要配置的主要项：
- 数据库连接信息
- JWT 密钥
- MinIO 对象存储
- DeepSeek API（可选，用于 AI 摘要）

## API 文档

项目集成了 Knife4j，启动后端后可访问：
- 管理后台 API：http://localhost:8881/terminal/doc.html
- 前端 API：http://localhost:8881/terminal/web/doc.html

## 部署

### 生产环境部署

```bash
# 后端打包
cd terminal-service
mvn clean package -DskipTests

# 前端打包
cd terminal-web
npm run build
```



## 开发指南

### 分支管理
- `master` - 主分支，用于发布
- `develop` - 开发分支

### 提交规范
- `feat` - 新功能
- `fix` - 修复 bug
- `docs` - 文档更新
- `refactor` - 代码重构
- `test` - 测试
- `chore` - 构建/依赖

## 相关项目

- [terminal-service](terminal-service/README.md) - 后端服务详细文档
- [terminal-web](terminal-web/README.md) - 前端项目详细文档

## 联系方式

- **作者**：By-Fly
- **邮箱**：flyfly725725@gmail.com、2323426000@qq.com
