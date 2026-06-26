# 终端旁的碎语 - 小程序端

基于 uni-app (Vue 3) 开发的博客小程序端，复用现有后端 API 接口。

## 技术栈

- **框架**: uni-app (Vue 3 + Composition API)
- **状态管理**: Pinia
- **UI 组件库**: uni-ui
- **Markdown 渲染**: mp-html
- **构建工具**: Vite

## 快速开始

```bash
# 安装依赖
npm install

# 微信小程序开发
npm run dev:mp-weixin

# 支付宝小程序开发
npm run dev:mp-alipay

# H5 开发
npm run dev:h5

# 构建微信小程序
npm run build:mp-weixin

# 构建 H5
npm run build:h5
```

## 项目结构

```
terminal-mp/
├── src/
│   ├── api/              # API 接口层
│   ├── components/       # 公共组件
│   ├── composables/      # 组合式函数
│   ├── pages/            # 页面
│   ├── stores/           # 状态管理
│   ├── static/           # 静态资源
│   ├── utils/            # 工具函数
│   ├── App.vue           # 根组件
│   ├── main.js           # 入口文件
│   ├── manifest.json     # 应用配置
│   ├── pages.json        # 页面路由配置
│   └── uni.scss          # 全局样式
├── package.json
├── vite.config.js
└── tsconfig.json
```

## 开发说明

1. 使用 HBuilderX 或 VS Code 进行开发
2. 微信小程序需要下载微信开发者工具
3. 开发时请参考 [uni-app 官方文档](https://uniapp.dcloud.net.cn/)

## 后端接口

复用现有后端 API，接口地址在 `src/utils/request.js` 中配置。

## 功能模块

- [x] 首页文章列表
- [x] 文章详情
- [x] 分类列表
- [x] 标签列表
- [x] 归档页面
- [x] 知识库
- [x] 碎记动态
- [x] 友链展示


- [x] 搜索功能
- [x] 关于页面
