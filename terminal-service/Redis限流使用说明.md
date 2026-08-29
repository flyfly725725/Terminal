# Redis 限流使用说明

## 1. 作用

Redis 限流用于限制一个接口在一段时间内的访问次数，主要防止：

- 登录接口被暴力尝试
- 验证码接口被频繁调用
- 搜索、上传等高成本接口被刷
- 多台服务部署时，各实例之间无法共享限流计数

本项目使用 `Redis + Lua + AOP 注解` 实现分布式限流。

## 2. 工作流程

```text
请求进入 Controller
        ↓
RateLimiterAspect 读取 @RateLimiter
        ↓
根据接口和客户端 IP 生成 Redis key
        ↓
Redis 原子执行 Lua 脚本
        ↓
未超过限制 → 执行业务方法
超过限制   → 返回 HTTP 429
```

Lua 脚本会在 Redis 中完成读取、计数和设置过期时间，整个过程是原子的，并发请求不会导致计数错误。

当前使用固定窗口算法。例如限制 `10 次/60 秒`：

- 第一次请求到达时开始计算 60 秒窗口
- 前 10 次请求正常执行
- 第 11 次及后续请求返回限流错误
- 60 秒结束后 Redis key 自动过期，重新计数

## 3. 代码位置

| 文件 | 作用 |
|---|---|
| `common/aspect/RateLimiter.java` | 限流注解 |
| `common/aspect/RateLimiterAspect.java` | 限流切面 |
| `common/config/RateLimiterConfig.java` | 注册 Lua 脚本 |
| `common/enums/LimiterType.java` | 限流类型 |
| `common/constant/RedisKeyConstants.java` | 构建 Redis key |
| `common/exception/GlobalExceptionHandler.java` | 返回 429、503 响应 |

以上代码都位于 `terminal-module-common/src/main/java/com/terminal/common` 下。

## 4. 如何给接口增加限流

在 Controller 方法上添加 `@RateLimiter`：

```java
@PostMapping("/login")
@RateLimiter(key = "auth:login", time = 60, count = 10, failOpen = false)
public Result login(...) {
    // 正常业务逻辑
}
```

参数说明：

| 参数 | 默认值 | 说明 |
|---|---:|---|
| `key` | `rate-limit` | 业务标识，不同接口使用不同值 |
| `time` | `60` | 时间窗口，单位为秒 |
| `count` | `100` | 时间窗口内允许的请求次数 |
| `limitType` | `IP` | 限流类型，支持按 IP 或全局限流 |
| `failOpen` | `true` | Redis 异常时是否继续执行业务 |

### 按 IP 限流

默认就是按 IP 限流，不同 IP 分别计数：

```java
@RateLimiter(key = "article:search", time = 60, count = 30)
```

### 全局限流

所有用户共享同一个计数器：

```java
@RateLimiter(
        key = "mail:send",
        time = 60,
        count = 20,
        limitType = LimiterType.DEFAULT,
        failOpen = false
)
```

全局限流适合保护邮件、AI 等有明确总容量限制的外部服务。普通接口优先使用 IP 限流，避免一个用户耗尽全局额度后影响所有人。

## 5. failOpen 怎么选择

### `failOpen = true`

Redis 连接异常时记录错误日志，但继续执行业务。

适合：

- 文章搜索
- 普通列表和详情查询
- 对可用性要求高的只读接口

### `failOpen = false`

Redis 连接异常时不执行业务，返回 HTTP 503。

适合：

- 登录、注册
- 发送验证码
- 修改密码
- 文件上传
- 防刷要求高的写接口

## 6. 当前限流策略

后台高风险接口：

| 接口 | 限制 | Redis 异常策略 |
|---|---:|---|
| 登录 | 10 次/分钟/IP | 拒绝请求 |
| 修改用户密码 | 5 次/10分钟/IP | 拒绝请求 |
| 注册 | 5 次/10分钟/IP | 拒绝请求 |
| 发送注册验证码 | 5 次/10分钟/IP | 拒绝请求 |
| 发送邮箱换绑验证码 | 5 次/10分钟/IP | 拒绝请求 |
| 创作者修改密码 | 5 次/10分钟/IP | 拒绝请求 |
| 文件上传 | 20 次/分钟/IP | 拒绝请求 |

前台 `terminal-web` 的 21 个公开接口已全部接入限流：

| 接口类型 | 限制 | Redis 异常策略 |
|---|---:|---|
| 首页文章列表 | 20 次/分钟/IP | 拒绝请求 |
| 文章搜索 | 30 次/分钟/IP | 继续执行业务 |
| 文章、分类、标签、归档、碎记、知识库分页或详情 | 60 次/分钟/IP | 继续执行业务 |
| 分类、标签、友链、碎记类型、统计、博客设置等轻量读取 | 120 次/分钟/IP | 继续执行业务 |
| 外部 HTTP 内容接口 | 10 次/分钟/IP | 拒绝请求 |
| 友链申请 | 3 次/小时/IP | 拒绝请求 |

## 7. Redis key 示例

```text
terminal:rate-limit:auth:login:ip:127.0.0.1:com.terminal.admin.controller.admin.AuthController:login
```

key 包含：

- 固定前缀 `terminal:rate-limit`
- 业务标识，例如 `auth:login`
- 限流目标，例如客户端 IP
- Controller 类名和方法名

因此不同接口、不同 IP 的计数互不影响。

## 8. 错误响应

### 请求超过限制

HTTP 状态码：`429 Too Many Requests`

```json
{
  "success": false,
  "message": "访问过于频繁，请稍后再试",
  "errorCode": "10009",
  "data": null
}
```

### 限流服务异常且禁止放行

HTTP 状态码：`503 Service Unavailable`

```json
{
  "success": false,
  "message": "限流服务异常，请稍后再试",
  "errorCode": "10010",
  "data": null
}
```

前端 Axios 拦截器会读取响应中的 `message` 并显示错误提示。

## 9. 部署注意事项

项目通过 `IpUtil` 获取客户端 IP，支持 IPv4 和 IPv6。

如果服务部署在 Nginx、网关或 CDN 后面，必须由代理覆盖客户端传入的转发请求头，不能直接信任用户提交的 `X-Forwarded-For`。否则攻击者可以伪造 IP 绕过限流。

Nginx 应确保：

```nginx
proxy_set_header X-Real-IP $remote_addr;
proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
```

同时不要让外部请求绕过 Nginx 直接访问后端端口。

## 10. 验证方法

以登录接口 `10 次/分钟/IP` 为例：

1. 在一分钟内使用同一个 IP 连续请求 10 次，接口正常处理。
2. 第 11 次请求应返回 HTTP 429 和错误码 `10009`。
3. 等待 Redis key 过期后再次请求，接口恢复正常。
4. 使用另一个 IP 请求，应使用独立计数器。
5. 停止 Redis 后测试：登录接口应返回 503，文章搜索应继续执行。

建议上线初期观察限流日志，根据实际访问量调整 `time` 和 `count`，不要一次给所有接口设置过低阈值。
