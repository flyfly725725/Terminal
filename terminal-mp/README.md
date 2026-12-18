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

### BeUI 公共组件约定

- 公共组件根节点绑定 `useThemeStore().themeClass`，使尚未完成页面改造的调用方也能即时切换主题。
  普通样式统一使用 `--beui-*` 变量；`mp-html` 的内联样式使用与令牌一致的具体色值，并随 `isDark` 重新计算。
- 富文本样式处理必须保留带属性的标签和标题 ID；代码块保留空白并横向滚动，不能强制拆词换行。
- Tab 页返回时保留已有列表；下拉刷新成功后再替换数据，失败重试需保留失败请求的分页或刷新语义。
- 触控尺寸使用 `max(88rpx, 44px)` 或至少 `44px`，不能将窄屏下的 `88rpx` 直接视为 `44px`。
- 二级吸顶筛选栏使用 `themeStore.headerHeight` 作为顶部偏移，并将层级保持在 Header 下方。
- 按月分组的分页接口优先使用 `pages` / `total` 判断结束，不能把月份分组数当作文章或碎记数量；追加时合并同月记录。
- 搜索条件与阅读章节切换时忽略旧请求响应；切换知识库章节后，正文渲染完成再将页面滚回顶部。

- 账户资料编辑必须等待详情首次成功加载后再开放保存；读取失败保留 Token 会话并提供重试，异步回填前核对当前会话，避免空资料覆盖或旧响应串号。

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
