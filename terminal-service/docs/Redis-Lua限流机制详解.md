# Redis + Lua 分布式限流机制详解

## 1. 整体架构

该限流方案由 4 个部分组成：

```
@RateLimiter 注解  →  RateLimiterAspect 切面  →  Lua 脚本  →  Redis 计数
     标记接口            拦截并执行限流            原子操作       存储计数
```

| 文件 | 职责 |
|------|------|
| `LimiterConfig.java` | 将 Lua 脚本注册为 Spring Bean |
| `RateLimiter.java` | 自定义注解，标注需要限流的接口方法 |
| `LimiterType.java` | 限流类型枚举（全局 / 按 IP） |
| `RateLimiterAspect.java` | AOP 切面，拦截注解方法并执行限流判断 |

---

## 2. Lua 脚本核心逻辑

```lua
local key = KEYS[1]                -- Redis key（由切面拼接生成）
local count = tonumber(ARGV[1])    -- 允许的最大请求次数
local time = tonumber(ARGV[2])     -- 时间窗口（秒）

-- 第一步：读取当前计数
local current = redis.call('get', key)

-- 第二步：如果已存在且超过限制，直接返回（触发限流）
if current and tonumber(current) > count then
    return tonumber(current)
end

-- 第三步：计数 +1
current = redis.call('incr', key)

-- 第四步：如果是第一次请求，设置过期时间（启动时间窗口）
if tonumber(current) == 1 then
    redis.call('expire', key, time)
end

-- 第五步：返回当前计数
return tonumber(current)
```

### 执行流程图

```
请求进入
    │
    ▼
GET key 获取当前计数 current
    │
    ├── current 存在 且 > count ──→ 返回 current（切面判断 > count，抛异常限流）
    │
    ▼
INCR key（计数 +1）
    │
    ├── current == 1（首次请求）──→ EXPIRE key time（设置过期时间）
    │
    ▼
返回 current（切面判断 <= count，放行）
```

### 关键设计点

| 要点 | 说明 |
|------|------|
| **原子性** | Lua 脚本在 Redis 中原子执行，不存在并发安全问题 |
| **惰性过期** | 只在计数为 1 时（首次请求）才设置 `expire`，避免每次请求都重置窗口 |
| **先读后判** | 先 `get` 判断是否超限，超限直接返回，不执行 `incr`，减少不必要的写操作 |
| **固定窗口** | 这是固定窗口算法，窗口从首次请求开始计算，经过 `time` 秒后自动清零 |

---

## 3. 限流 Key 的生成规则

在 `RateLimiterAspect.getCombineKey()` 中拼接：

```
基础格式：{自定义key}:{类全限定名}-{方法名}

示例：
  全局限流  →  "rate_limit:com.focus.web.controller.ArticleController-findArticleList"
  IP限流    →  "rate_limit:192.168.1.100:com.focus.web.controller.ArticleController-findArticleList"
```

| 限流类型 | Key 组成 |
|----------|----------|
| `DEFAULT`（全局） | `注解key` + `类名-方法名` |
| `IP`（按IP） | `注解key` + `客户端IP:` + `类名-方法名` |

---

## 4. 注解参数说明

```java
@RateLimiter(key = "rate_limit", time = 60, count = 100, limitType = LimiterType.IP)
```

| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| `key` | String | `""` | Redis key 前缀，用于区分不同业务的限流 |
| `time` | int | `60` | 时间窗口，单位：秒 |
| `count` | int | `100` | 窗口内允许的最大请求次数 |
| `limitType` | LimiterType | `DEFAULT` | `DEFAULT` 全局共享计数，`IP` 每个 IP 独立计数 |

---

## 5. 切面执行流程

```
1. 请求进入 Controller 方法
2. @Before 切面拦截 @RateLimiter 注解
3. 读取注解参数：time、count、limitType
4. 拼接限流 key（可能包含客户端 IP）
5. 执行 Lua 脚本，传入 key、count、time
6. Lua 返回当前计数 number
7. 判断：number > count？
   ├── 是 → 抛出 429 异常："访问过于频繁，请稍后再试"
   └── 否 → 放行，正常执行业务方法
```

---

## 6. 算法特性分析

### 固定窗口计数器（Fixed Window Counter）

**优点：**
- 实现简单，基于 Redis 原生命令
- Lua 脚本原子执行，无需分布式锁
- 内存占用小，每个 key 只存一个计数器

**缺点：**
- **临界突刺问题**：在窗口交界处，可能出现短暂的 2 倍流量
  - 例如：限流 100 次/分钟，第 59 秒来了 100 次，第 61 秒（新窗口）又来 100 次
  - 实际 2 秒内通过了 200 次，超出预期
- **窗口不平滑**：请求集中在一个窗口内会触发限流，即使整体速率不高

**适用场景：**
- 接口防刷、防爬虫
- 对精度要求不高的通用限流
- 分布式环境下的统一限流

---

## 7. 完整调用示例

```java
@RestController
@RequestMapping("/article")
public class ArticleController {

    /**
     * 查询文章列表 - 限制每个IP每秒最多10次请求
     */
    @PostMapping("/list")
    @RateLimiter(key = "article:list", time = 1, count = 10, limitType = LimiterType.IP)
    public Result<List<ArticleRspVO>> list(@RequestBody ArticleReqVO reqVO) {
        return Result.success(articleService.findList(reqVO));
    }

    /**
     * 发布文章 - 全局限制每分钟最多5次
     */
    @PostMapping("/publish")
    @RateLimiter(key = "article:publish", time = 60, count = 5)
    public Result<Void> publish(@RequestBody ArticlePublishReqVO reqVO) {
        articleService.publish(reqVO);
        return Result.success();
    }
}
```

---

## 8. 限流触发后的响应

当请求被限流时，切面抛出 `ResponseStatusException`，HTTP 状态码为 **429 Too Many Requests**：

```json
{
    "status": 429,
    "error": "访问过于频繁，请稍后再试"
}
```

如果项目有全局异常处理器，会被 `GlobalExceptionHandler` 捕获并返回统一格式。

---

## 9. 与你的项目集成要点

你的项目（terminal-service）与来源项目的差异：

| 差异点 | 来源项目 | 你的项目 |
|--------|----------|----------|
| Web 框架 | Spring Boot 3.x (`jakarta.servlet`) | Spring Boot 2.x (`javax.servlet`) |
| 异常处理 | `ResponseStatusException` | `BizException` + `ResultCodeEnum` |
| 返回格式 | Spring 默认错误格式 | `Result<T>` 统一包装 |

**集成时需要调整：**
1. `import` 语句：`jakarta.servlet` → `javax.servlet`
2. 异常抛出：`ResponseStatusException` → `BizException(ResultCodeEnum.XXX)`
3. RedisTemplate 泛型：补充 `<String, Object>` 避免警告
