# 后台管理 · 极简浅色 HTML 原型

直接用浏览器打开 `index.html` 或 `minimal.html`。两者进入同一套原型。
暖色编辑部与深色数据台已删除，无第三方依赖，不连接真实后台。

## 菜单与接口依据

- 菜单名称、分组、顺序与路径依据 `terminal-web/src/layouts/admin/components/AdminMenu.vue`。
- 模拟接口映射集中在 `mock-data.js` 的 `API_PATHS`，来源为 `terminal-web/src/api/admin/`。
- 普通响应使用 `{ success, data, message }`。
- 分页响应将 `data` 数组及 `current / size / total / pages` 放在顶层，与 `useCrudTable.js` 一致。
- 所有数值、用户与内容均为虚构示例，不代表当前数据库数据。

| 视图 | 数据格式依据 |
| --- | --- |
| 仪表盘 | `articleTotalCount / categoryTotalCount / tagTotalCount / pvTotalCount`；碎记取分页 `total` |
| 浏览趋势 | `pvDates / pvCounts`，仅文章 PV；不虚构 UV、月增长或用户统计 |
| 发布热点 | 日期到发布数的映射 |
| 分类、标签分布 | 分类使用 `{ name, value }[]`；标签使用 `{ name: [], count: [] }` |
| 文章列表 | `id / title / cover / isTop / isPublish / createTime` |
| 文章查询 | `title / status / startDate / endDate / current / size`，`status` 为 `null / 0 / 1` |
| 文章编辑 | `id / title / content / cover / summary / categoryId / tags / status` |
| 文章详情 | 标签使用 `tagIds` 数组，进入表单时映射到 `tags` |
| 其他管理列表 | 对应现有 Vue 页面的表格字段和状态枚举 |
| 系统监控 | `MonitorOverview / MonitorTraffic / MonitorPerformance / MonitorUptime` 等组件 |
| 博客设置 | `name / author / logo / avatar / introduction / aboutId` 与四个 `*Homepage` 字段 |

## 交互范围

- 全部现有菜单均可进入；真实路由保留为 HTML 锚点，支持前进、后退与直接定位。
- 仪表盘保留五项统计、文章 PV 趋势、发布热点、分类分布、标签分布，并增加最近文章入口。
- 文章管理支持标题、状态、日期组合查询，页大小切换、翻页、置顶、编辑、预览及确认删除。
- 文章编辑使用真实字段，正文以 Markdown 文本编辑与预览；此独立原型不提供上传和 AI 摘要。
- 分类、标签、知识库、碎记、友链、反馈、用户、角色、错误、访问明细提供字段列表与只读详情。
- 互动管理支持评论、点赞、收藏切换；系统监控展示对应模块的模拟指标。
- 博客设置保存到当前页面内存；所有操作刷新后恢复，均不触发真实 API 请求。
- 顶部太阳／月亮图标可切换白天、黑夜模式；优先恢复上次选择，首次进入跟随系统偏好。
  浏览器允许时保存主题偏好，本地存储禁用时仍可正常切换。
- 模拟文章编辑不重新计算分类、标签分布、历史 PV 和发布热点，图表用于视觉参考。

## 原型维护约定

后台设计原型必须先核对真实菜单、接口调用与消费字段；视觉布局可以重新设计，业务名称、
枚举与数据结构应延续现有实现。展示值可模拟，不能据此宣称已读取真实数据库或已接通接口。
原型保持独立目录与本地相对资源引用，确认后再移植到业务组件。

文字配色优先保证阅读对比度：标题和正文使用深色，辅助信息也保持清晰可读；操作、
成功、草稿和删除分别采用明确的蓝、绿、棕和红色，不使用低对比度浅灰承载主要信息。

侧栏主菜单使用 15px、子菜单使用 14px 字号，并保留至少 42px 的菜单行高度，保证导航清晰易读。

明暗主题切换需覆盖菜单、图表、表格、输入控件与弹窗；图标提示对应下一次切换的目标模式，
并同步可访问名称与状态。主题持久化失败不能阻止页面初始化或当前会话切换。
