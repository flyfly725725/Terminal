# terminal 项目规则

本文件是 Codex 在仓库根目录 `terminal` 下工作的项目级规则。规则参考
`terminal-service/AGENTS.md`、`terminal-service/.claude/rules/` 以及现有各端代码整理而成。

## 1. 适用范围与规则优先级

- 本规则适用于仓库根目录及其所有子项目。
- 当前用户需求和系统/开发者指令优先于本文件。
- 修改某个子项目时，先读取该目录下更近的 `AGENTS.md`；更近的规则优先于本文件。
- 后端 `terminal-service/AGENTS.md` 是后端工作的具体规则，优先于本文件和
  `terminal-service/.claude/rules/` 中的旧规则。
- `terminal-web/.claude/rules/` 是 Vue Web 主应用的具体规则。不要把 Web 端规则直接套用到
  Nuxt 或 uni-app，也不要把后端规则套用到前端。
- 规则与代码现状冲突时，先核对真实实现，再修正规则或明确改造方案；不要为了满足模板而重构项目。

## 2. 仓库结构与模块边界

这是一个前后端分离的多端博客系统：

- `terminal-service`：Spring Boot 后端。
  - `terminal-module-common`：公共 DO、Mapper、异常、结果类、工具、配置和切面。
  - `terminal-module-auth`：登录、用户认证、Token 与权限相关能力。
  - `terminal-module-search`：Lucene 搜索和索引相关能力。
  - `terminal-module-admin`：管理员与创作者后台业务、管理接口。
  - `terminal-module-mp`：小程序后端接口。
  - `terminal-web`：前台接口和后端启动模块。它与根目录的 `terminal-web` 不是同一个项目。
- `terminal-web`：Vue 3 + Vite Web 主应用，包含读者前台、创作者工作台和管理员后台。
- `terminal-nuxt3-web`：Nuxt 3 SSR 应用，按 Nuxt 的目录和运行约定维护。
- `terminal-mp`：uni-app 小程序及多端应用，使用 Vue 3 和 Pinia。

模块边界要求：

- 新需求先判断属于后端、Web、Nuxt 还是小程序，再定位到对应目录。
- 公共后端实体、Mapper 和基础能力只维护在 `terminal-module-common`，不要在业务模块复制定义。
- 后端管理员/创作者接口、前台接口和小程序接口分别遵循所属模块已有风格。
- 后端接口契约发生变化时，必须全局检查 Web、Nuxt 和小程序的调用方。
- 不要混淆 `terminal-service/terminal-web` 与根目录 `terminal-web` 的职责。

## 3. 通用开发原则

- 先理解需求和现有实现，再修改代码；不确定的业务语义不要凭空猜测。
- 修改前先搜索同类实现、方法定义和全部调用方，优先复用已有 API、Service、Mapper、VO、组件和工具。
- 不要编造不存在的类、方法、字段、路由或接口返回结构；调用前确认签名和实际路径。
- 保持修改范围与需求一致，不在普通需求中顺手重命名模块、重构分层或替换技术栈。
- 跨端修改要同时检查请求路径、认证方式、返回结构、分页字段和错误处理。
- 排查部署或跨浏览器问题时，不能用源码默认配置代替运行态结论；必须结合实际构建产物、请求状态码、响应内容和服务端运行配置判断。
- 不要提交密码、Token、数据库凭据、对象存储密钥或 API Key；配置文件中的敏感值使用本地环境注入。
- `target`、`node_modules`、`dist`、`.nuxt`、`.output` 等生成物或依赖目录不作为源码修改目标，除非需求明确要求。

## 4. 后端开发规则

后端详细规则以 `terminal-service/AGENTS.md` 为准。以下是必须保持的核心约定。

### 4.1 分层与职责

后端当前真实分层为：

`Controller -> Service -> Mapper -> DO`

- Controller 负责参数接收、接口暴露、权限/校验注解和调用 Service，不写业务细节。
- Service 是业务编排核心，可以直接组合一个或多个 Mapper；不要强行引入当前项目没有形成的
  `ApplicationService`、`DomainService` 或 `Repository`。
- Mapper 负责数据库访问，公共 Mapper 位于 `terminal-module-common/src/main/java/com/terminal/common/domain/mapper`。
- 数据库实体统一使用 `DO`，位于 `terminal-module-common/src/main/java/com/terminal/common/domain/entity`。

### 4.2 命名、返回与注解

- 控制器、服务接口、服务实现、Mapper、实体、请求和响应对象分别使用
  `*Controller`、`*Service`、`*ServiceImpl`、`*Mapper`、`*DO`、`*ReqVO`、`*RspVO`。
- 后台 VO 使用 `com.terminal.admin.model.vo.*`，前台 VO 使用 `com.terminal.web.model.vo.*`，不要混用。
- 方法名优先延续现有的 `addXxx`、`publishXxx`、`deleteXxx`、`updateXxx`、
  `findXxxList`、`findXxxPageList`、`findXxxDetail`、`searchXxx` 风格。
- 普通接口返回 `Result`，分页接口返回 `PageResult`，使用项目已有的 `success(...)` 工厂方法。
- 业务异常使用 `BizException`，错误码优先复用 `ResultCodeEnum`，禁止新造重复的异常或 Result 包装类。
- Controller 沿用 `@RestController`、`@RequestMapping`、`@PostMapping`、`@ApiOperation` 和
  `@ApiOperationLog`；后台权限沿用现有 `@PreAuthorize` 写法。
- 校验沿用当前后端的 `javax.validation`，不要在普通需求中切换到 `jakarta.validation`。
- 多表写入或需要原子性的 Service 方法使用 `@Transactional(rollbackFor = Exception.class)`。

### 4.3 数据访问与查询

- ORM 使用 MyBatis-Plus；复用已有 Mapper 方法，新增查询前先全局搜索。
- 能批量查询就不要在循环中逐条查库，尤其是文章、分类、标签及其关联关系，必须避免 N+1。
- 关联数据优先批量查询后在 Service 内存组装；DO 到 RspVO 的转换保持现有 builder 风格。
- 遵循现有 `isDeleted` 逻辑删除方案，不要未经确认改成物理删除；查询条件保持与现有实现一致。
- 需要 Markdown 转换、字数统计或阅读时长时，优先复用现有工具类。
- 接口日志沿用 `@ApiOperationLog` 和现有 `Slf4j` 风格，日志包含关键业务 ID 或参数。
- 监控统计查询依赖日聚合表时，包含当天或聚合数据缺失的范围必须回退原始监控日志，避免时间范围调整后返回空数据。

### 4.4 旧规则冲突处理

`terminal-service/.claude/rules/Checklist.md` 中的
`ApplicationService -> DomainService -> Repository`、禁止 ApplicationService 直接访问 Mapper、
强制使用 `@Log` 以及手动处理 `tenantId` 等条目与当前后端真实实现不一致。
这些条目不适用于本仓库；以后端 `terminal-service/AGENTS.md` 和实际代码为准。

### 4.5 后端文件读取限制

- 后端工作中禁止读取 `pom.xml`、`src/main/resources/application.yml`、
  `src/main/resources/application-*.yml`、 `resources\config`下的文件、以及 `src/main/resources` 下的其他文件，除非用户明确授权。
- 如果需要修改 Mapper XML，必须先向用户发起文件读取申请，并列出需要读取或修改的具体文件。
- 修改配置或数据库相关内容时，严谨核对目标文件和敏感信息范围，不把本地凭据写入仓库。

## 5. Vue Web 主应用规则

`terminal-web/.claude/rules/` 中有更详细的前端规则，修改该目录时必须同时遵守。核心约定如下：

- 使用 Vue 3 Composition API 和 `<script setup>`；当前主应用以 JavaScript/ES6+ 为主，不引入 Options API。
- 页面文件、组件、组合式函数、Store、API 函数和路由命名遵循现有 kebab-case、PascalCase、camelCase 约定。
- 保持组件结构清晰：import、响应式状态、computed、watch、生命周期钩子、方法定义按现有顺序组织。
- 使用 `@` 指向 `src/`；组件通信通过明确的 props、emits 和必要的 `defineExpose` 完成。
- `v-for` 必须提供稳定的 `:key`；动态属性使用 `:`，事件使用 `@`；保持现有 4 空格缩进和局部格式风格。
- API 请求只能通过 `@/axios` 实例；请求函数放在 `src/api/admin/` 或 `src/api/frontend/`，不要在页面或组件中硬编码后端 URL。
- 当前接口以 POST 和对象参数为主，业务代码按 `res.success`、`res.data` 处理项目标准返回结构。
- 后台页面位于 `/admin` 路由体系并受路由守卫保护，前台页面不能暴露后台管理功能；路由标题沿用 `meta.title`。
- 前台登录后的头像主入口按现有角色权限进入个人工作区；可进入创作者中心的用户跳转创作者首页，“我的互动”保留为独立菜单入口。
- 前台 Header 登录后仅展示清晰可点击的头像，不在导航栏并排展示昵称；未登录入口使用可识别的登录图标和文字。
- 创作者文章管理列表沿用前台首页文章条目的排版与分隔线风格，但标题尾部不显示悬停箭头；标题输入框不显示内置清除按钮，发布状态使用横向选项并保留当前标题条件查询，列表状态用图标和文字区分；标题点击进入预览，不重复设置预览操作，编辑和删除位于条目右下。分页固定在页面底部、文章区下方，筛选与分页不随文章列表滚动，仅文章列表独立滚动。
- 创作者文章列表缺少封面时使用纯色缩略图背景，居中显示 30×30 的 `terminal-web/src/assets/noimage.png`，不使用文章标题作为占位内容。
- Web 端 Element Plus 输入控件聚焦时仅由组件外层显示焦点状态，内层原生输入不得出现 Flowbite 额外添加的矩形边框或阴影；多行文本框保留组件自身的整框焦点边框。
- 创作者中心 Header 保留返回前台、主题切换和移动端导航入口，不展示用户头像、昵称或账户下拉菜单。
- Store 使用 Pinia Setup Store，优先复用现有 `user`、菜单和博客设置状态，不重复维护同一份全局状态。
- 复用现有 `FormDialog`、图表组件和布局模式；图表需要在 mounted 初始化、watch 更新，并在 unmounted 销毁。
- 在 `onMounted` 注册的全局事件必须在 `onUnmounted` 清理。
- 浏览器监控的页面访问事件必须支持立即上报，并在 `visibilitychange`、`pagehide` 等移动端生命周期中提供 Beacon 失败后的网络兜底；匿名标识生成不能因浏览器禁用本地存储而中断采集。
- UI 继续使用项目已有的 Element Plus、Tailwind CSS、Flowbite 和自定义样式体系；新增界面兼顾暗色模式、响应式布局和现有视觉规范。
- Vite 开发环境使用 Element Plus 自动导入且页面按需加载时，调整依赖预优化配置后需验证后台路由实际渲染；排除 Element Plus 预优化时须显式预优化其 CommonJS 依赖（如 `dayjs` 及使用的插件），避免浏览器直接加载时缺少默认导出。
- ECharts 6 图表不要继续使用已弃用的 `grid.containLabel`；需要保留轴标签空间时使用 `outerBoundsMode: 'same'` 和 `outerBoundsContain: 'axisLabel'`。
- Element Plus 组件的受限枚举属性（如 `el-tag` 的 `type`）必须传入支持的值，不要用空字符串表示默认状态。
- 后台表格存在固定列时，表头和行底色需同步设置 Element Plus 的 `--el-table-header-bg-color`、`--el-table-tr-bg-color`，避免固定列与普通列在滚动状态下色值不同。
- 后台侧边栏左上角品牌标识保留蓝色斜体 `Terminal` 文字，折叠时缩小显示；调整侧栏时不要替换成字母图标。
- 后台侧栏宽度动画期间保持菜单内容宽度稳定；跟随主内容区尺寸变化的 ECharts 图表需限制 `resize()` 频率，避免每一帧重复绘制。
- 管理后台侧边栏切换复用菜单 Store 的集中状态；禁止菜单挂载时批量预加载全部后台路由，路由预加载应采用用户悬停或聚焦后的短延迟，并在离开时取消；侧栏与标签栏的布局动画保持时长一致，避免长时间动画放大主内容区重排。

## 6. Nuxt SSR 与 uni-app 规则

### 6.1 `terminal-nuxt3-web`

- 遵循 Nuxt 3 的页面、布局、组合式函数、Store、插件和服务端渲染约定；不要直接复制 Vite Web 的目录结构或生命周期假设。
- 先检查当前 Nuxt 应用已有的请求封装、运行时配置和状态管理，再新增接口或页面。
- 复用后端返回结构和认证约定，但以 Nuxt 应用当前实现为准处理 SSR、客户端状态和环境变量。
- 修改后至少执行该应用已有的 `npm run build` 或与需求匹配的验证命令。

### 6.2 `terminal-mp`

- 遵循 uni-app 的跨端 API、页面注册和生命周期约定，页面清单维护在现有 `pages.json`。
- 使用项目已有的 `src/api`、请求工具、Pinia Store、公共组件和静态资源，不在页面中重复封装请求或硬编码服务地址。
- 涉及平台能力时明确验证目标平台，至少检查微信小程序构建；需要时补充 H5 或其他目标构建。
- 兼容不同屏幕和小程序运行环境，不使用只适用于浏览器 DOM 的实现，除非代码已有平台判断。
- 小程序登录态以响应式 Token 会话为准，不依赖用户资料字段是否加载完成；网络失败不等同于会话失效，旧请求的鉴权失败响应不得清除新登录取得的 Token。
- 小程序触控操作在窄屏下保持至少 44px 点击区域；表情等较长的可选项列表使用 uni-app `scroll-view`，并验证面板展开后不会被视口遮挡。
- 小程序 tab 页需要在登录后重新显示时刷新数据的，使用 `onShow` 处理首次加载和返回刷新；不要只依赖 `onMounted`，因为切换 tab 不会重新挂载已有页面。

## 7. 前后端接口协作

- 后端标准返回保持 `success`、`data`、`message`，分页按项目现有 `current`、`size`、`total`、`pages` 字段处理。
- 根目录 Web 开发环境通常通过 `/api` 代理到后端上下文 `/blog`；修改后端上下文、端口或代理时同步检查各端配置。
- 认证 Token、权限角色和游客/登录用户可访问范围必须以前后端现有实现为准；不要仅修改客户端隐藏按钮来代替后端鉴权。
- 新增或修改接口时同时检查请求对象、响应对象、错误码、分页参数、权限注解及所有客户端调用方。

## 8. 开发流程与验证

1. 明确需求所属应用和模块，读取根规则及目标目录下的最近规则。
2. 搜索同类页面、Controller、Service、Mapper、API 函数、Store 和组件，确认可复用实现。
3. 读取必要的现有代码，确认方法签名、数据结构、路由和调用关系后再编辑。
4. 以最小范围完成修改，避免无关格式化、生成物和元数据变更。
5. 根据影响范围运行验证：后端执行匹配的 Maven 编译/测试，Web/Nuxt 执行 `npm run build`，小程序执行目标平台构建。
6. 检查 `git diff --check`、变更文件和调用方；确认没有敏感信息、无关改动或误加入生成物。

提交前至少确认：

- 是否遵循了目标模块的真实分层和命名，而不是套用其他项目模板？
- 是否复用了已有方法和组件，且没有编造方法、字段或接口？
- 是否避免循环查库、N+1、重复状态和重复返回包装？
- 是否检查了修改对其他端和其他调用方的影响？
- 是否保持了校验、异常、日志、认证、逻辑删除和响应结构的一致性？
- 前端是否考虑暗色模式、响应式布局、事件清理和后台权限边界？

## 9. 规则维护与 Git

- 项目真实结构发生变化时，先更新受影响目录最近的规则，再要求代码遵守新规则。
- 只有在用户纠正理解、发现稳定的新规范、修复架构性问题或明显优化开发流程时，才提炼通用规则；普通需求不要无条件修改规则文件。
- 保留用户已有的未提交修改；不要使用 `git reset --hard`、`git checkout --` 或其他破坏性命令覆盖它们。
- 未收到明确的提交或推送要求时，不主动 commit、push，也不为当前任务自动暂存无关文件。
- 新建文档、源码或配置前先确认目标路径和版本控制意图；不要把密钥、依赖目录或构建产物纳入提交。
- 新增加的非测试代码文件需要纳入 Git 管理；测试类保留在本地，不执行 `git add` 或提交。

## 10.Git 规范

- 创建非测试代码文件后，将该文件纳入版本控制；测试类不纳入 Git 管理。
- 暂存时检查忽略规则和工作区已有改动，不批量暂存无关文件。
- 提交git时，提交信息必须填写，且使用中文
- .gitignore 中忽略的文件不需要提交


## 11. 提交前自查清单

- 是否遵循了当前项目真实分层，而不是套用了别的项目架构？
- 新接口是否放在正确模块：`admin` 或 `web`？
- 是否复用了已有 `Service`、`Mapper`、`ReqVO`、`RspVO`？
- 是否误用了 `jakarta.validation`？本项目当前应优先使用 `javax.validation`。
- 是否误用了 `BusinessException` / `@Log`？本项目当前应使用 `BizException` / `@ApiOperationLog`。
- 新增查询是否避免了循环查库和 N+1？
- 删除逻辑是否与当前表的 `isDeleted` 方案一致？
- 返回值是否仍然统一为 `Result` / `PageResult`？
- 命名、包路径、注解风格是否与所在模块保持一致？

## 12. 规则维护原则

- 如果后续项目真实结构发生变化，优先更新本文件，再要求代码遵守。
- 规则必须服务于当前项目，而不是让当前项目去迁就外部模板。
- 当规则与现有仓库实际情况冲突时，以“先核对代码现状、再修正规则或明确改造方案”为准。

## 13.代码格式化

与 IDEA 默认格式化（Ctrl+Alt+L）保持一致，写代码时严格遵守以下规范，不需要额外运行格式化工具：

### 缩进与换行

- 4 空格缩进，续行缩进 8 空格（双倍缩进）
- 左大括号不换行（类、方法、控制语句均如此）
- 每行最大 120 字符
- 方法之间空一行

### Stream / 链式调用换行规则

- **短链不换行**：stream 链总长 ≤ 120 字符时写在一行
- **超长链才换行**：超过 120 字符时在 `.stream()` 后换行，续行缩进 8 空格
- `Collectors.toMap` 三参数较短时写一行，嵌套 `Collectors`（如 groupingBy + reducing）允许换行

### 注释格式

- 前后端所有新增的显式声明方法都必须添加说明业务目的的中文注释；构造器、Lombok 自动生成方法和
  框架内联回调除外。
- Java 方法使用展开的多行 Javadoc，JavaScript/Vue 方法使用多行 JSDoc；注释应说明方法承担的业务
  职责，禁止只把方法名直译一遍。

- Javadoc 注释必须展开为多行格式：

  ```java
  /**
   * 列表查询
   */
  ```

  禁止单行格式 `/** 列表查询 */`

- 字段上的注解写在一行，禁止拆成多行：

  ```java
  @NotNull(message = "商品不能为空", groups = {Insert.class, Update.class})
  private Long productId;
  ```

## 14.代码质量
- [ ] 是否编造了不存在的方法？（**禁止**，必须先 Grep 确认方法名）
- [ ] 返回类型 / 参数类型是否匹配？（检查方法签名，不要想当然）
- [ ] 实体类是否同时有 `@Data` + `@NoArgsConstructor`？（**必须**）
- [ ] 新增/更新/删除是否加了 `@Log`？（**必须**）
- [ ] 是否手动设置了 `tenantId`？（**禁止**，自动处理）

## 15.业务质量
- [ ] 是否优先复用了现有方法？（不要第一时间写新查询）
- [ ] 修改是否影响了其他调用方？（全局搜索调用处）
- [ ] 不确定的需求是否先问了用户？（不要想当然乱改）
- [ ] 统计指标名称存在同音或笔误歧义时，是否等用户确认业务含义后再实现？

---

## 16.开发流程

```
1. 理解需求 → 不确定就问，不要猜
2. 查 Skill → skills/INDEX.md 找对应模块
3. 读现有代码 → 理解设计意图，不要轻易改架构
4. 复用优先 → 先找现有方法，再扩展，最后才写新的
5. 自查清单 → 逐项检查上面的约束
```

**质量 > 速度**：多花 5 分钟理解业务，少花 30 分钟反复修改。

---

### 规则提炼

**绝对规则**：每次对话结束后，必须提炼通用规则并更新到文档。

**触发条件**（任一满足即必须更新）：
- [ ] 用户纠正了我的理解
- [ ] 我发现了新的代码规范
- [ ] 我修复了架构性问题
- [ ] 我优化了开发流程
