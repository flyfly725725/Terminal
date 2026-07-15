# 本项目开发规则

## 1. 适用范围

- 本规则适用于当前仓库 `terminal-service`。
- 当前项目为博客后端，按模块拆分为：
  - `terminal-module-admin`：
  - 后台管理接口与后台业务
  - `terminal-web`：前台接口与前台业务
  - `terminal-module-common`：公共实体、Mapper、异常、工具、切面、常量
  - `terminal-module-jwt`：登录与鉴权相关能力
  - `terminal-module-search`：搜索相关能力
- 写规则、改代码、做 Code Review，都以本项目当前真实实现为准，不套用其他项目的分层模板。

## 2. 当前项目真实分层

### 2.1 分层结构

本项目当前采用的主分层是：

`Controller -> Service -> Mapper -> DO`

补充说明：

- Controller 负责参数接收、接口暴露、权限注解、调用 Service。
- Service 承担主要业务编排、参数校验补充、DO/VO 转换、事件发布。
- Mapper 负责数据库访问，位于 `terminal-module-common/src/main/java/com/terminal/common/domain/mapper`。
- 实体统一使用 `DO` 命名，位于 `terminal-module-common/src/main/java/com/terminal/common/domain/entity`。
- 当前仓库没有形成稳定的 `ApplicationService -> DomainService -> Repository` 分层，不要硬套这套结构去“改造”现有代码。

### 2.2 修改时的基本要求

- Controller 不写业务细节，只做入参接收和转发。
- Service 可以直接依赖 Mapper；这是当前项目既有实现，不视为越层。
- 新增功能时，优先复用已有 `Service` 与 `Mapper` 方法。
- 不要为了“架构统一”引入当前项目不存在的 `DomainService`、`Repository`、`ApplicationService`。
- 若确实要做大规模分层重构，必须单独确认，不能在普通需求中顺手改架构。

## 3. 模块边界

- 后台管理接口放在 `terminal-module-admin`。
- 前台展示接口放在 `terminal-web`。
- 公共 DO、Mapper、异常、结果类、工具类放在 `terminal-module-common`。
- 不要在 `admin` 或 `web` 模块重复定义公共 DO / Mapper。
- 后台 VO 与前台 VO 分开维护，即使字段相近，也不要直接混用两个模块下的请求/响应对象。

## 4. 命名与目录约定

### 4.1 类命名

- 控制器：`*Controller`
- 服务接口：`*Service`
- 服务实现：`*ServiceImpl`
- 持久层：`*Mapper`
- 数据库实体：`*DO`
- 请求对象：`*ReqVO`
- 响应对象：`*RspVO`
- 通用下拉项对象：优先复用 `SelectRspVO`

### 4.2 包路径风格

- 后台 VO 放在 `com.terminal.admin.model.vo.*`
- 前台 VO 放在 `com.terminal.web.model.vo.*`
- 公共实体放在 `com.terminal.common.domain.entity`
- 公共 Mapper 放在 `com.terminal.common.domain.mapper`

### 4.3 方法命名

优先贴合本项目现有命名：

- 新增：`addXxx`、`publishXxx`
- 删除：`deleteXxx`
- 更新：`updateXxx`
- 列表：`findXxxList`、`findXxxPageList`
- 详情：`findXxxDetail`
- 下拉：`findXxxSelectList`
- 搜索：`searchXxx`

要求：

- 方法名先和同模块现有风格保持一致，再考虑抽象统一。
- 不要在同一模块里一部分叫 `list`，另一部分又突然改成 `queryList`，除非该模块已有明确约定。

## 5. 数据层约定

### 5.1 实体与表名

- 数据库实体统一用 `DO`，例如 `ArticleDO`、`CategoryDO`。
- 表名当前统一为 `t_` 前缀，如 `t_article`、`t_category`。
- 新增 DO 时，保持现有 Lombok 风格：`@Data`、`@Builder`、`@NoArgsConstructor`、`@AllArgsConstructor`。
- 主键沿用当前项目风格，通常使用 `@TableId(type = IdType.AUTO)`。

### 5.2 Mapper 使用

- 复用已有 Mapper 自定义方法，不要重复发明近似查询。
- 新增 Mapper 方法前，先全局搜索是否已有可复用方法，例如按文章 ID、分类 ID、标签 ID 的批量查询。
- 能批量查就不要循环单条查，避免 N+1。
- 列表页、详情页涉及分类或标签时，优先先批量查关联，再在内存中组装。

### 5.3 逻辑删除

- 使用 `isDeleted` 字段控制逻辑删除。
- 已有逻辑删除的表，删除操作优先遵循现有实现；不要未经确认改成物理删除。
- 查询时注意补 `isDeleted = false` 条件，保持和现有代码一致。

## 6. Service 编码规范

- Service 是当前项目业务核心层，允许直接组合多个 Mapper 完成业务。
- 一个接口内如果同时写入多张表或需要保证原子性，使用 `@Transactional(rollbackFor = Exception.class)`。
- 需要埋点或异步联动时，沿用现有事件机制，通过 `ApplicationEventPublisher` 发布事件。
- 不要在循环中频繁查询数据库；优先先收集 ID，再批量查询后组装。
- 分页接口统一返回 `PageResult`；普通接口统一返回 `Result`。
- DO 转 RspVO 时，优先保持当前项目的 builder 风格。

## 7. Controller 规范

- Controller 统一加 `@RestController` 与 `@RequestMapping`。
- 接口注解沿用现有组合：`@PostMapping` + `@ApiOperation` + `@ApiOperationLog`。
- 需要后台权限的接口，沿用 `@PreAuthorize("hasRole('ROLE_ADMIN')")`。
- 有校验需求的请求对象，在 Controller 参数上加 `@Validated`。
- 当前项目大量查询接口也使用 `POST + RequestBody`，新增接口时优先与所属模块现有风格一致，不自行切成另一套 REST 风格。

## 8. 校验规范

- 当前项目实际使用的是 `javax.validation`，不是 `jakarta.validation`。
- 新增或修改 ReqVO 时，沿用 `javax.validation.constraints.*`。
- 常用注解包括：`@NotBlank`、`@NotNull`、`@Size` 等。
- 若某个文件所在模块已经统一了校验写法，优先跟随该模块，不在同一目录下混用两套规范。

## 9. 异常与返回规范

- 当前项目业务异常统一使用 `BizException`。
- 优先复用 `ResultCodeEnum` 中已有错误码。
- 日志先记录清楚异常上下文，再抛业务异常。
- 返回对象统一使用：
  - 普通返回：`Result.success(...)`
  - 分页返回：`PageResult.success(...)`
- 不要新造另一套返回包装结构。
- 禁止模糊消息如"操作失败"

## 10. 日志与接口埋点

- 当前项目接口操作日志使用 `@ApiOperationLog`。
- 新增 Controller 接口时，原则上都补上 `@ApiOperationLog(description = "...")`。
- `description` 使用中文，直接描述接口行为，例如“文章发布”“获取文章详情”。
- Service 内记录日志时，保持现有 `Slf4j` 风格，日志内容带关键业务 ID 或关键参数。

## 11. 查询与组装规则

- 查询范围要精准，按实际条件查，不做无意义全表扫描。
- 涉及文章、分类、标签关联时，优先使用批量关联查询，而不是循环按单 ID 查询。
- 已有批量方法时优先复用，例如按多个文章 ID 查询关联关系。
- 组装展示数据时，允许在 Service 内完成 DO -> RspVO 转换，这是当前项目常规做法。
- 需要 Markdown 转 HTML、统计字数、阅读时长等逻辑时，优先复用已有工具类，如 `MarkdownHelper`、`MarkdownStatsUtil`。

## 12. 现有技术选型约定

- ORM 使用 MyBatis-Plus。
- 分页使用 MyBatis-Plus `Page`，返回使用项目封装的 `PageResult`。
- Redis 访问沿用 `RedisTemplate<String, Object>`。
- 接口文档注解使用 Swagger 2 风格，如 `@Api`、`@ApiOperation`、`@ApiModel`。
- 需要布尔删除标记时，沿用 `isDeleted` 字段。
- 需要时间字段时，沿用 `LocalDateTime` / `LocalDate` 的现有使用方式。

## 13. 禁止事项

- 禁止照搬其他项目规则，尤其是当前仓库不存在的 `DomainService`、`Repository`、`ApplicationService` 约束。
- 禁止把当前项目的 `javax.validation` 强行替换成 `jakarta.validation`，除非做的是明确的升级改造。
- 禁止把当前项目的 `BizException` 强行替换成另一套异常体系。
- 禁止新增与现有返回结构重复的 Result 包装类。
- 禁止在普通需求中顺手重构整个模块命名或分层。
- 禁止出现 N+1 查询，尤其是在文章、分类、标签关联场景。
- 禁止编造 Mapper / Service 方法名；调用前先搜索确认。

## 14. 改代码前的检查顺序

1. 先定位需求属于 `admin` 还是 `web`。
2. 再搜索同类 Controller 和 Service 的已有实现。
3. 再确认是否已有可复用 Mapper 方法和 VO。
4. 最后才决定新增方法、字段或对象。

## 15. 提交前自查清单

- 是否遵循了当前项目真实分层，而不是套用了别的项目架构？
- 新接口是否放在正确模块：`admin` 或 `web`？
- 是否复用了已有 `Service`、`Mapper`、`ReqVO`、`RspVO`？
- 是否误用了 `jakarta.validation`？本项目当前应优先使用 `javax.validation`。
- 是否误用了 `BusinessException` / `@Log`？本项目当前应使用 `BizException` / `@ApiOperationLog`。
- 新增查询是否避免了循环查库和 N+1？
- 删除逻辑是否与当前表的 `isDeleted` 方案一致？
- 返回值是否仍然统一为 `Result` / `PageResult`？
- 命名、包路径、注解风格是否与所在模块保持一致？

## 16. 规则维护原则

- 如果后续项目真实结构发生变化，优先更新本文件，再要求代码遵守。
- 规则必须服务于当前项目，而不是让当前项目去迁就外部模板。
- 当规则与现有仓库实际情况冲突时，以“先核对代码现状、再修正规则或明确改造方案”为准。

## 17.代码格式化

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

## 18.Git 规范

- 创建新文件后，必须执行 `git add .` 将新文件纳入版本控制
- 在所有代码开发和格式化完成后统一 `git add .` 即可
- .gitignore 中忽略的文件不需要提交
