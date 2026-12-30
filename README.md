

<p align="center"><img width ='100' height ='100' src='https://oss.byfly.top/blog/44c556a1d0af4fb3b9dc587e8611f940.png'></p>
<h1 align="center" >Terminal</h1>
<p align="center">
    <a href='https://gitee.com/achen-gg/terminal/stargazers'><img src='https://gitee.com/achen-gg/terminal/badge/star.svg?theme=white' alt='star'></img></a>
</p>

[English](./README_EN.md)

![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.11-brightgreen)
![Vue](https://img.shields.io/badge/Vue-3.5.42-brightgreen)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue)
![License](https://img.shields.io/badge/License-MIT-yellow)

一款现代化的前后端分离博客系统，基于 Spring Boot 4  + Vue 3 构建，提供完整的博客管理功能和优雅的用户体验。

>访问地址：https://byfly.top
>
>现部署版本为3.0版本，1.0和2.0均已停止维护！
>

### 里程碑升级
- 正式发布 Terminal 3.0 全新视觉与交互体系，覆盖 PC 端与小程序端。
- 小程序端全面焕新为与 PC 端一致的 UI 风格，支持系统明暗主题跟随与自定义悬浮胶囊导航。

### 架构与视觉重构
- 全面重构用户端前台页面与首页四类侧栏卡片，切换为全新 UI 极简中性配色与交互体系。
- 创作者中心与管理后台全面统一 UI 设计语言，移除 ECharts 并将管理表格操作列升级统一配色。

### 新增功能
- 前台新增忘记密码重置流程，后台用户管理新增一键重置密码功能。
- 将 Sa-Token 持久层切换为 Redis 存储，避免后端服务重启后用户登录态与 Token 失效。
- PC 前台新增「随机漫步」入口，支持在已发布文章中智能去重随机探索。
- 管理后台与创作者中心新增基于 Redis 的在线会话 / 登录设备管理，支持查看设备信息并安全强制下线。
- 新增「站点更新日志」前后台模块，记录博客每个版本的迭代历程。
- Markdown 多图排版支持拖放上传。

### 体验优化
- 完善文章详情页快捷编辑入口、互动操作栏、原创/转载来源说明及标题入场动效。
- 调整登录失效后的路由策略，鉴权失效与退出后统一返回公开首页，减少跳转打断。
- 优化创作者中心互动页排版布局与系统监控数据上报链路。
- 统一全局提示信息样式并优化登录流程。
- 参照 Apple Liquid Glass 重构小程序底部液态玻璃菜单栏，修复跨格点击瞬移并优化路由切页自然过渡体验。
- 优化后台仪表盘配色与布局，修复侧栏展开闪动及下拉框裁切问题。
- 分类与标签列表新增页内序号列，前台首页置顶文章改为右上角小红点标识，前台注册成功新增彩带动效。

## 🚀 主要特性

- **前后端分离架构**：Spring Boot 4 后端 + Vue 3 前端，开发效率高，维护成本低
- **完整的管理后台**：文章、分类、标签、知识库、友链等全功能管理
- **Markdown 支持**：内置 Markdown 编辑器，支持丰富的文本格式化
- **全文检索**：基于 Lucene 实现的高效文章搜索
- **文件管理**：集成 MinIO、七牛云对象存储，支持文件上传和管理
- **AI 智能集成**：集成 DeepSeek API 提供智能摘要生成
- **响应式设计**：适配各种设备尺寸，移动端友好
- **Sa-Token 认证**：轻量级、高性能的认证授权框架
- **数据统计**：文章访问量统计和可视化仪表盘
- **小程序支持**：基于 uni-app 的微信小程序端

## 🛠 技术栈

### 后端技术

| 技术 | 版本 | 说明 |
|------|------|------|
| Spring Boot | 4.0.11 | 后端框架 |
| MyBatis-Plus | 3.5.19 | ORM 持久层框架 |
| MySQL | 8.0 | 数据库，JDBC 驱动 MySQL Connector/J 为 8.0.33 |
| Sa-Token | 1.46.0 | 认证授权框架 |
| Lucene | 8.11.1 | 全文搜索引擎 |
| MinIO Java SDK | 8.2.1 | MinIO 对象存储客户端 |
| 七牛云 Java SDK | 7.19.0 | 七牛云对象存储客户端 |
| DeepSeek API | `deepseek-chat` | 摘要生成使用的模型标识 |
| Redis | 由部署环境决定 | 缓存和会话存储，使用 Spring Data Redis 4.0.10 |

### 前端技术

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.5.42 | Web 端前端框架 |
| Vite | 8.2.2 | Web 端构建工具 |
| BeUI（`beui-vue`） | 0.3.1 | UI 组件库 |
| Element Plus | 2.14.5 | UI 组件库 |
| Tailwind CSS | 3.4.19 | CSS 框架 |
| Pinia | 2.3.1 | 状态管理 |
| Vue Router | 4.6.4 | 路由管理 |
| Axios | 1.20.0 | HTTP 客户端 |
| Nuxt | 3.21.2 | `terminal-nuxt3-web` 的 SSR 框架 |

### 小程序技术

| 技术 | 版本 | 说明 |
|------|------|------|
| uni-app | `3.0.0-alpha-5010320260611001` | 小程序开发框架 |
| Vue | 3.5.38 | 前端框架 |
| Pinia | 2.3.1 | 状态管理 |
| Vite | 5.2.8 | 构建工具 |

## 📁 项目结构

```
terminal/
├── terminal-service/           # 后端服务根目录
│   ├── pom.xml                # 后端父 POM
│   ├── terminal-module-common/    # 公共模块
│   ├── terminal-module-auth/        # 认证授权模块（Sa-Token）
│   ├── terminal-module-search/      # 搜索模块
│   ├── terminal-module-admin/       # 管理后台模块
│   └── terminal-web/               # 后端启动模块
├── terminal-web/                   # 前端项目（Web 端）
│   └── src/
│       ├── api/                    # API 接口
│       ├── components/             # 公共组件
│       ├── composables/            # 组合式函数
│       ├── layouts/                # 布局组件
│       ├── pages/                  # 页面视图
│       ├── router/                 # 路由配置
│       └── stores/                 # 状态管理
├── terminal-mp/                    # 小程序项目
│   └── src/
│       ├── api/                    # API 接口
│       ├── components/             # 公共组件
│       ├── composables/            # 组合式函数
│       ├── pages/                  # 页面
│       ├── stores/                 # 状态管理
│       └── utils/                  # 工具函数
└── terminal-nuxt3-web/            # Nuxt 3 前端（SSR 版本）
```

## ✨页面预览

### 前端

<table class="terminal-image-gallery terminal-image-gallery--3" data-columns="3" role="presentation">
<tbody>
<tr>
<td><img src="https://minio.byfly.top/blog/f78471a1d7e74037bd680f429a385e6b.png" alt="图片" loading="lazy" /></td>
<td><img src="https://minio.byfly.top/blog/83d1419ccf314cc4a4766e3816f2234f.png" alt="图片" loading="lazy" /></td>
<td><img src="https://minio.byfly.top/blog/eb97171a0af34bfc84ea2265913c4216.png" alt="图片" loading="lazy" /></td>
</tr>
</tbody>
</table>

### 后台管理

<table class="terminal-image-gallery terminal-image-gallery--4" data-columns="4" role="presentation">
<tbody>
<tr>
<td><img src="https://oss.byfly.top/2026/12/30/e947ba0905374579a3a1effb11af6678.png" alt="8c97cb3af1ea0cf19973480e8cff55ca.png" loading="lazy" /></td>
<td><img src="https://oss.byfly.top/2026/12/30/e8d35d8d4fba4cbb8fdcde9413e65024.png" alt="d67b051b3096d42540ddc6434a4a8ae0.png" loading="lazy" /></td>
<td><img src="https://oss.byfly.top/2026/12/30/a0e832812e6340bfa5871f1e7dabfbb8.png" alt="88b8305ee6ff4d45c44473b4fa98a5d6.png" loading="lazy" /></td>
<td><img src="https://oss.byfly.top/2026/12/30/1f76fab9f1e94386906058a46843a1b7.png" alt="5bf1d62f33c229b691cafb2fe401765c.png" loading="lazy" /></td>
</tr>
</tbody>
</table>

### 小程序端

<table class="terminal-image-gallery terminal-image-gallery--4" data-columns="4" role="presentation">
<tbody>
<tr>
<td><img src="https://minio.byfly.top/blog/45a1bf96691d4963b6615129364da4be.jpg" alt="微信图片_20261218092905_81_2.jpg" loading="lazy" /></td>
<td><img src="https://minio.byfly.top/blog/55ba76f5ddf44fa98d476ac0bf2ae79d.jpg" alt="微信图片_20261218092905_82_2.jpg" loading="lazy" /></td>
<td><img src="https://minio.byfly.top/blog/8a0a9b76c8c34576992ece73ce40ac3e.jpg" alt="微信图片_20261218092905_83_2.jpg" loading="lazy" /></td>
<td><img src="https://minio.byfly.top/blog/4a86033a50234cd7a8aa53475411d7a1.jpg" alt="微信图片_20261218092905_84_2.jpg" loading="lazy" /></td>
</tr>
</tbody>
</table>

## 📦 快速开始

### 环境要求

- **后端**：JDK 17+, Maven 3.6+, MySQL 8.0+
- **Web 前端**：Node.js 20.19+（20.x）或 22.12+，npm 8+
- **小程序**：微信开发者工具

### 后端启动

```bash
# 进入后端目录
cd terminal-service

# 编译项目
mvn clean install

# 运行项目
cd terminal-web
mvn spring-boot:run
```

后端默认端口：`8881`

### 前端启动（Web 端）

```bash
# 进入前端目录
cd terminal-web

# 安装依赖
npm install

# 运行开发服务器
npm run dev
```

前端默认端口：`5173`

### 小程序端启动

```bash
# 进入小程序目录
cd terminal-mp

# 安装依赖
npm install

# 微信小程序开发
npm run dev:mp-weixin

# 构建微信小程序
npm run build:mp-weixin
```

### 访问地址

| 服务 | 地址 |
|------|------|
| 前台首页 | http://localhost:5173 |
| 管理后台 | http://localhost:5173/admin |
| API 文档（开发环境） | http://localhost:8881/blog/doc.html |
| 小程序端 | 使用微信开发者工具导入 `terminal-mp/dist/build/mp-weixin` |

## 🔧 核心功能

### 前台展示

- **文章模块**：文章列表、详情阅读、分类筛选、标签筛选
- **知识库模块**：知识库浏览、目录导航、上下篇切换
- **搜索模块**： Lucene 全文搜索
- **归档模块**：文章按月份归档
- **友链模块**：友链展示与申请
- **统计模块**：文章/分类/标签/PV 统计

### 后台管理

- **仪表盘**：数据统计、可视化图表
- **文章管理**：文章发布、编辑、删除、置顶
- **知识库管理**：知识库维护、目录编辑、发布管理
- **分类管理**：分类 CRUD
- **标签管理**：标签 CRUD
- **友链管理**：友链审核、编辑
- **文件管理**： MinIO 文件上传
- **博客设置**：基本信息配置
- **用户管理**：密码修改

### 小程序端

- **首页**：博客信息、统计、最新文章
- **文章列表**：分页加载、下拉刷新
- **文章详情**：Markdown 渲染、上下篇导航
- **分类浏览**：分类列表、分类文章
- **标签浏览**：标签云、标签文章
- **归档**：按年月归档的时间线
- **知识库**：知识库列表、目录、文章
- **碎碎念**：动态列表
- **友情链接**：友链展示
- **搜索**：文章搜索、搜索历史
- **关于**：博主信息、统计、功能菜单

## ⚙️ 配置说明

### 核心配置文件

后端配置文件位于 `terminal-service/terminal-web/src/main/resources/application.yml`

主要配置项：

```yaml
# 数据库配置
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/terminal
    username: root
    password: your_password

# MinIO 配置
minio:
  endpoint: http://localhost:9000
  accessKey: minioadmin
  secretKey: minioadmin
  bucketName: terminal

# Sa-Token 配置
sa-token:
  token-name: Authorization
  timeout: 86400
  active-timeout: -1
  is-concurrent: true
  token-style: uuid

# Lucene 配置
lucene:
  indexDir: /data/lucene/index

# DeepSeek AI 配置
ai:
  url: https://api.deepseek.com/v1/chat/completions
  apiKey: your_api_key
```

### 小程序配置

小程序配置文件位于 `terminal-mp/src/manifest.json`

需要配置：
- 微信小程序 AppID
- 后端 API 地址

## 🐳 部署说明

### Docker 部署（推荐）

```bash
# 1. 构建前端
cd terminal-web
npm run build

# 2. 打包后端
cd ../terminal-service
mvn clean package -DskipTests

# 3. 使用 Docker Compose 启动
docker-compose up -d
```

### 小程序发布

```bash
# 1. 构建小程序
cd terminal-mp
npm run build:mp-weixin

# 2. 使用微信开发者工具导入 dist/build/mp-weixin 目录
# 3. 上传代码并提交审核
```

### 生产环境注意事项

1. 修改 `application-prod.yml` 中的数据库连接信息
2. 配置正确的 MinIO 、七牛云对象存储服务地址
3. 设置安全的 Sa-Token 密钥
4. 配置反向代理（Nginx）处理静态资源
5. 启用 HTTPS 安全连接
6. 小程序需要配置合法域名

## 📈 技术亮点

1. **事件驱动**：使用 Spring Event 实现文章发布、删除等操作的异步处理
2. **定时任务**：自动记录每日 PV 统计数据
3. **搜索引擎**：启动时自动初始化 Lucene 索引
4. **Markdown 渲染**：支持自定义链接属性和图片处理
5. **邮件通知**：友链审核结果自动发送邮件通知
6. **多端支持**：Web 端 + 小程序端，复用同一套后端 API
7. **黑名单**：IP黑名单，支持一键拉黑异常访问
8. **系统监控**：自动分析流量信息、证书信息、访问IP明细等日志

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！

1. Fork 本项目
2. 创建特性分支 (`git checkout -b feature/xxx`)
3. 提交更改 (`git commit -m 'Add xxx'`)
4. 推送分支 (`git push origin feature/xxx`)
5. 创建 Pull Request

## 📄 许可证

本项目基于 MIT 许可证开源，详情请参阅 [LICENSE](./LICENSE) 文件。

## 📧 联系方式

- 项目主页：https://byfly.top
- 问题反馈：https://gitee.com/achen-gg/terminal/issues

---

如果你喜欢这个项目，欢迎 star 🌟 支持！
