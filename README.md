## Terminal 博客系统
一款现代化的前后端分离博客系统，基于 Spring Boot + Vue 3 构建，提供完整的博客管理功能和优雅的用户体验。

### 🚀 主要特性
- 前后端分离架构 ：Spring Boot 后端 + Vue 3 前端，开发效率高
- 完整的管理后台 ：文章、分类、标签、知识库等全功能管理
- Markdown 支持 ：内置 Markdown 编辑器，支持丰富的文本格式化
- 全文检索 ：基于 Lucene 实现的高效文章搜索
- 文件管理 ：集成 MinIO 对象存储，支持文件上传和管理
- AI 集成 ：集成 DeepSeek API 提供智能摘要生成
- 响应式设计 ：适配各种设备尺寸，移动端友好
- JWT 认证 ：安全的用户认证和授权机制
- 数据统计 ：文章访问量统计和可视化仪表盘
### 🛠 技术栈
后端 ：Spring Boot 2.7, MyBatis Plus, MySQL 8.0, Spring Security, JWT, Lucene, MinIO
前端 ：Vue 3.2, Vite 4.3, Element Plus, Tailwind CSS, Pinia, Vue Router

### 📁 项目结构

```
terminal/
├── terminal-service/           # 后端服务根目录
│   ├── pom.xml                # 后端父 POM
│   ├── terminal-module-common/    # 公共模块
│   │   └── src/main/java/com/terminal/common/
│   │       ├── aspect/             # AOP切面
│   │       ├── config/             # 配置类
│   │       ├── constant/           # 常量
│   │       ├── domain/              # 领域模型
│   │       ├── enums/               # 枚举
│   │       ├── exception/          # 异常处理
│   │       ├── model/               # 模型
│   │       └── utils/               # 工具类
│   ├── terminal-module-jwt/        # JWT认证模块
│   ├── terminal-module-search/      # 搜索模块
│   ├── terminal-module-admin/       # 管理后台模块
│   │   └── src/main/java/com/terminal/admin/
│   │       ├── config/              # 配置类
│   │       ├── controller/         # 控制器
│   │       ├── event/               # 事件处理
│   │       │   └── subscriber/     # 事件订阅者
│   │       ├── model/               # 数据模型
│   │       ├── schedule/            # 定时任务
│   │       ├── service/            # 服务层
│   │       │   └── impl/           # 服务实现
│   │       └── utils/              # 工具类
│   └── terminal-web/               # 后端启动模块
└── terminal-web/                   # 前端项目
    └── src/
        ├── api/                    # API 接口
        │   ├── admin/              # 管理后台 API
        │   └── frontend/           # 前端展示 API
        ├── assets/                 # 静态资源
        ├── components/             # 公共组件
        ├── composables/            # 组合式函数
        ├── layouts/                # 布局组件
        │   ├── admin/              # 后台布局
        │   └── frontend/           # 前端布局
        ├── pages/                  # 页面视图
        │   ├── admin/              # 后台页面
        │   └── frontend/           # 前端页面
        ├── router/                 # 路由配置
        └── stores/                 # 状态管理
```

### 📦 快速开始
```
# 前端启动
cd terminal-web
npm install
npm run dev

# 后端启动
cd terminal-service
mvn clean install
cd terminal-web
mvn spring-boot:run
```
### 🔗 访问地址  
- 访问地址：[https://byfly.top](https://byfly.top)
- API文档： http://localhost:8881/terminal/doc.html
- 
### 🔧 核心功能
后台管理 ：文章发布编辑、分类标签管理、知识库维护、文件上传、系统设置、数据统计
前端展示 ：文章列表与详情、分类标签筛选、文章归档、全文搜索、知识库浏览

### 🎯 项目目标
提供一个功能完整、易于部署和定制的博客系统，帮助开发者快速搭建个人或企业博客平台。系统设计注重性能、安全性和用户体验，同时保持代码的可维护性和扩展性。

### 🤝 贡献
欢迎提交 Issue 和 Pull Request，一起完善这个项目！