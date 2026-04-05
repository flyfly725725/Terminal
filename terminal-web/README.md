# weblog-vue3

基于 Vue 3 构建的博客系统前端项目，采用现代化的技术栈和响应式设计。

## 技术栈

- **前端框架**: Vue 3 + Composition API
- **UI 框架**: Element Plus + Tailwind CSS
- **路由管理**: Vue Router
- **状态管理**: Pinia
- **Markdown 编辑器**: md-editor-v3
- **构建工具**: Vite
- **HTTP 客户端**: Axios
- **日期处理**: Moment.js

## 功能特性

### 前端功能
- 响应式博客首页展示
- 文章列表分页浏览
- 文章详情阅读
- 分类和标签筛选
- 博主个人信息展示
- 文章搜索与过滤
- 访问统计显示

### 后台管理功能
- 文章管理（增删改查）
- 分类管理
- 标签管理
- 用户管理
- 博客设置配置
- 文章封面上传
- Markdown 内容编辑

## 项目结构

```
src/
├── api/                 # API 接口定义
├── assets/             # 静态资源
├── components/         # 公共组件
├── layouts/            # 页面布局
├── pages/              # 页面组件
│   ├── admin/          # 管理后台页面
│   └── frontend/       # 前台页面
├── stores/             # Pinia 状态管理
└── utils/              # 工具函数
```

## 依赖库

- `vue` - 核心框架
- `vue-router` - 路由管理
- [pinia] - 状态管理
- `element-plus` - UI 组件库
- `tailwindcss` - CSS 框架
- `axios` - HTTP 请求
- `moment` - 日期处理
- `md-editor-v3` - Markdown 编辑器
- `flowbite` - JavaScript 组件库

## 推荐开发环境

- [VSCode](https://code.visualstudio.com/) + [Volar](https://marketplace.visualstudio.com/items?itemName=Vue.volar) (并禁用 Vetur) + [TypeScript Vue Plugin (Volar)](https://marketplace.visualstudio.com/items?itemName=Vue.vscode-typescript-vue-plugin)

## 项目启动

### 环境准备

确保已安装 Node.js 和 npm

### 安装依赖

```sh
npm install
```

### 开发模式运行

```sh
npm run dev
```

### 生产构建

```sh
npm run build
```

## 主要页面

### 前台页面
- 首页 (`/`) - 博客文章列表展示
- 文章详情页 (`/article/:id`) - 单篇文章阅读
- 分类列表页 (`/category/list`) - 按分类浏览文章
- 标签列表页 (`/tag/list`) - 按标签浏览文章
- 归档列表页 (`/archive/list`) - 按时间归档文章

### 后台管理页面
- 登录页 (`/admin/login`)
- 仪表盘 (`/admin/index`)
- 文章管理 (`/admin/article/list`)
- 分类管理 (`/admin/category/list`)
- 标签管理 (`/admin/tag/list`)
- 用户管理 (`/admin/user/list`)
- 博客设置 (`/admin/settings`)

## 配置项

项目支持以下配置：
- 博客基本信息（标题、副标题、描述）
- 博主信息（头像、昵称、简介）
- 第方平台链接（GitHub、Gitee、知乎、CSDN）
- 外观主题设置

## 部署说明

构建后的文件位于 `dist/` 目录，可部署到任意静态文件服务器。确保服务器配置支持 HTML5 History 模式以正确处理路由。