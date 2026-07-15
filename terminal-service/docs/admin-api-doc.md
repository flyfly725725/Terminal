# 后台管理接口文档

> 基础路径：`/admin`
>
> 认证方式：需要在请求头携带 Token，且当前用户必须拥有 `admin` 角色
>
> 响应格式：统一返回 `Result` 或 `PageResult`

---

## 一、后台用户管理

### 1. 获取当前登录用户信息

- **接口地址**：`POST /admin/user/info`
- **接口描述**：获取当前登录用户的基本信息
- **权限要求**：admin 角色

**请求参数**：无

**响应参数**：

| 字段 | 类型 | 说明 |
|------|------|------|
| username | String | 用户名 |
| email | String | 邮箱 |

**响应示例**：

```json
{
  "success": true,
  "code": "200",
  "message": "success",
  "data": {
    "username": "admin",
    "email": "admin@example.com"
  }
}
```

---

### 2. 用户分页列表

- **接口地址**：`POST /admin/user/list`
- **接口描述**：分页查询用户列表，支持按用户名、邮箱、状态筛选
- **权限要求**：admin 角色

**请求参数**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| current | Long | 否 | 当前页码，默认 1 |
| size | Long | 否 | 每页数量，默认 10 |
| username | String | 否 | 用户名（模糊查询） |
| email | String | 否 | 邮箱（模糊查询） |
| state | Integer | 否 | 用户状态：0正常，1冻结，2已删除 |

**请求示例**：

```json
{
  "current": 1,
  "size": 10,
  "username": "",
  "state": 0
}
```

**响应参数**：

| 字段 | 类型 | 说明 |
|------|------|------|
| total | Long | 总记录数 |
| current | Long | 当前页码 |
| size | Long | 每页数量 |
| pages | Long | 总页数 |
| data | Array | 用户列表 |
| data[].uuid | String | 用户UUID |
| data[].username | String | 用户名 |
| data[].nickname | String | 用户昵称 |
| data[].email | String | 邮箱 |
| data[].avatar | String | 头像 |
| data[].state | Integer | 用户状态：0正常，1冻结，2已删除 |
| data[].createTime | String | 创建时间 |

**响应示例**：

```json
{
  "success": true,
  "code": "200",
  "message": "success",
  "total": 100,
  "current": 1,
  "size": 10,
  "pages": 10,
  "data": [
    {
      "uuid": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
      "username": "admin",
      "nickname": "管理员",
      "email": "admin@example.com",
      "avatar": "https://example.com/avatar.jpg",
      "state": 0,
      "createTime": "2025-01-01 00:00:00"
    }
  ]
}
```

---

### 3. 用户详情

- **接口地址**：`POST /admin/user/detail`
- **接口描述**：获取指定用户的详细信息，包括角色列表
- **权限要求**：admin 角色

**请求参数**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| uuid | String | 是 | 用户UUID |

**请求示例**：

```json
{
  "uuid": "a1b2c3d4-e5f6-7890-abcd-ef1234567890"
}
```

**响应参数**：

| 字段 | 类型 | 说明 |
|------|------|------|
| uuid | String | 用户UUID |
| username | String | 用户名 |
| nickname | String | 用户昵称 |
| avatar | String | 头像 |
| location | String | 位置 |
| email | String | 邮箱 |
| gender | String | 性别 |
| remark | String | 备注 |
| occupation | String | 职业 |
| source | String | 用户来源 |
| state | Integer | 用户状态：0正常，1冻结，2已删除 |
| loginIp | String | 最后登录IP |
| createTime | String | 创建时间 |
| updateTime | String | 更新时间 |
| roles | Array | 角色标识列表 |

**响应示例**：

```json
{
  "success": true,
  "code": "200",
  "message": "success",
  "data": {
    "uuid": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
    "username": "admin",
    "nickname": "管理员",
    "avatar": "https://example.com/avatar.jpg",
    "location": "北京",
    "email": "admin@example.com",
    "gender": "男",
    "remark": "系统管理员",
    "occupation": "工程师",
    "source": "ADMIN_CREATE",
    "state": 0,
    "loginIp": "127.0.0.1",
    "createTime": "2025-01-01 00:00:00",
    "updateTime": "2025-01-01 00:00:00",
    "roles": ["ADMIN", "CREATOR"]
  }
}
```

---

### 4. 新增用户

- **接口地址**：`POST /admin/user/add`
- **接口描述**：创建新用户，自动分配默认角色（READER）
- **权限要求**：admin 角色

**请求参数**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| username | String | 是 | 用户名，2-20个字符 |
| nickname | String | 否 | 用户昵称 |
| email | String | 是 | 邮箱，需符合邮箱格式 |
| password | String | 是 | 密码，6-20个字符 |
| gender | String | 否 | 性别 |
| remark | String | 否 | 备注 |

**请求示例**：

```json
{
  "username": "newuser",
  "nickname": "新用户",
  "email": "newuser@example.com",
  "password": "123456",
  "gender": "男",
  "remark": "普通用户"
}
```

**响应参数**：

| 字段 | 类型 | 说明 |
|------|------|------|
| success | Boolean | 是否成功 |
| message | String | 提示信息 |

**响应示例**：

```json
{
  "success": true,
  "code": "200",
  "message": "success"
}
```

**错误码**：

| 错误码 | 说明 |
|--------|------|
| 20041 | 用户名已存在 |
| 20042 | 邮箱已存在 |

---

### 5. 更新用户

- **接口地址**：`POST /admin/user/update`
- **接口描述**：更新用户基本信息
- **权限要求**：admin 角色

**请求参数**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| uuid | String | 是 | 用户UUID |
| username | String | 否 | 用户名，2-20个字符 |
| nickname | String | 否 | 用户昵称 |
| email | String | 否 | 邮箱 |
| gender | String | 否 | 性别 |
| remark | String | 否 | 备注 |
| occupation | String | 否 | 职业 |
| location | String | 否 | 位置 |

**请求示例**：

```json
{
  "uuid": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "nickname": "新昵称",
  "gender": "女"
}
```

**响应示例**：

```json
{
  "success": true,
  "code": "200",
  "message": "success"
}
```

**错误码**：

| 错误码 | 说明 |
|--------|------|
| 20040 | 用户不存在 |
| 20041 | 用户名已存在 |

---

### 6. 删除用户

- **接口地址**：`POST /admin/user/delete`
- **接口描述**：逻辑删除用户，同时删除关联的认证信息和角色关系
- **权限要求**：admin 角色

**请求参数**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| uuid | String | 是 | 用户UUID |

**请求示例**：

```json
{
  "uuid": "a1b2c3d4-e5f6-7890-abcd-ef1234567890"
}
```

**响应示例**：

```json
{
  "success": true,
  "code": "200",
  "message": "success"
}
```

**错误码**：

| 错误码 | 说明 |
|--------|------|
| 20040 | 用户不存在 |

---

### 7. 更新用户状态（冻结/解冻）

- **接口地址**：`POST /admin/user/state/update`
- **接口描述**：冻结或解冻用户账号
- **权限要求**：admin 角色

**请求参数**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| uuid | String | 是 | 用户UUID |
| state | Integer | 是 | 用户状态：0正常，1冻结 |

**请求示例**：

```json
{
  "uuid": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "state": 1
}
```

**响应示例**：

```json
{
  "success": true,
  "code": "200",
  "message": "success"
}
```

**错误码**：

| 错误码 | 说明 |
|--------|------|
| 20040 | 用户不存在 |
| 20043 | 参数错误（state 只能为 0 或 1） |

---

## 二、后台角色管理

### 1. 角色分页列表

- **接口地址**：`POST /admin/role/list`
- **接口描述**：分页查询角色列表，支持按角色标识、名称筛选
- **权限要求**：admin 角色

**请求参数**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| current | Long | 否 | 当前页码，默认 1 |
| size | Long | 否 | 每页数量，默认 10 |
| roleKey | String | 否 | 角色标识（模糊查询） |
| roleName | String | 否 | 角色名称（模糊查询） |

**请求示例**：

```json
{
  "current": 1,
  "size": 10,
  "roleKey": "",
  "roleName": ""
}
```

**响应参数**：

| 字段 | 类型 | 说明 |
|------|------|------|
| total | Long | 总记录数 |
| current | Long | 当前页码 |
| size | Long | 每页数量 |
| pages | Long | 总页数 |
| data | Array | 角色列表 |
| data[].id | String | 角色ID |
| data[].roleKey | String | 角色标识 |
| data[].roleName | String | 角色名称 |
| data[].description | String | 角色描述 |
| data[].sortOrder | Integer | 排序 |
| data[].createTime | String | 创建时间 |

**响应示例**：

```json
{
  "success": true,
  "code": "200",
  "message": "success",
  "total": 3,
  "current": 1,
  "size": 10,
  "pages": 1,
  "data": [
    {
      "id": "1",
      "roleKey": "ADMIN",
      "roleName": "管理员",
      "description": "系统管理员",
      "sortOrder": 1,
      "createTime": "2025-01-01 00:00:00"
    },
    {
      "id": "2",
      "roleKey": "CREATOR",
      "roleName": "创作者",
      "description": "内容创作者",
      "sortOrder": 2,
      "createTime": "2025-01-01 00:00:00"
    },
    {
      "id": "3",
      "roleKey": "READER",
      "roleName": "阅读者",
      "description": "普通阅读用户",
      "sortOrder": 3,
      "createTime": "2025-01-01 00:00:00"
    }
  ]
}
```

---

### 2. 角色详情

- **接口地址**：`POST /admin/role/detail`
- **接口描述**：获取角色详细信息，包括关联用户数量
- **权限要求**：admin 角色

**请求参数**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | String | 是 | 角色ID |

**请求示例**：

```json
{
  "id": "1"
}
```

**响应参数**：

| 字段 | 类型 | 说明 |
|------|------|------|
| id | String | 角色ID |
| roleKey | String | 角色标识 |
| roleName | String | 角色名称 |
| description | String | 角色描述 |
| sortOrder | Integer | 排序 |
| createTime | String | 创建时间 |
| updateTime | String | 更新时间 |
| userCount | Integer | 关联用户数量 |

**响应示例**：

```json
{
  "success": true,
  "code": "200",
  "message": "success",
  "data": {
    "id": "1",
    "roleKey": "ADMIN",
    "roleName": "管理员",
    "description": "系统管理员",
    "sortOrder": 1,
    "createTime": "2025-01-01 00:00:00",
    "updateTime": "2025-01-01 00:00:00",
    "userCount": 5
  }
}
```

**错误码**：

| 错误码 | 说明 |
|--------|------|
| 20050 | 角色不存在 |

---

### 3. 新增角色

- **接口地址**：`POST /admin/role/add`
- **接口描述**：创建新角色
- **权限要求**：admin 角色

**请求参数**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| roleKey | String | 是 | 角色标识，2-20个字符，需唯一 |
| roleName | String | 是 | 角色名称，2-20个字符 |
| description | String | 否 | 角色描述 |
| sortOrder | Integer | 否 | 排序，默认 0 |

**请求示例**：

```json
{
  "roleKey": "EDITOR",
  "roleName": "编辑",
  "description": "内容编辑者",
  "sortOrder": 4
}
```

**响应示例**：

```json
{
  "success": true,
  "code": "200",
  "message": "success"
}
```

**错误码**：

| 错误码 | 说明 |
|--------|------|
| 20051 | 角色标识已存在 |

---

### 4. 更新角色

- **接口地址**：`POST /admin/role/update`
- **接口描述**：更新角色信息
- **权限要求**：admin 角色

**请求参数**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | String | 是 | 角色ID |
| roleKey | String | 否 | 角色标识，2-20个字符 |
| roleName | String | 否 | 角色名称，2-20个字符 |
| description | String | 否 | 角色描述 |
| sortOrder | Integer | 否 | 排序 |

**请求示例**：

```json
{
  "id": "2",
  "roleName": "创作者",
  "description": "内容创作者，可以发布文章"
}
```

**响应示例**：

```json
{
  "success": true,
  "code": "200",
  "message": "success"
}
```

**错误码**：

| 错误码 | 说明 |
|--------|------|
| 20050 | 角色不存在 |
| 20051 | 角色标识已存在 |

---

### 5. 删除角色

- **接口地址**：`POST /admin/role/delete`
- **接口描述**：逻辑删除角色，有用户关联时禁止删除
- **权限要求**：admin 角色

**请求参数**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | String | 是 | 角色ID |

**请求示例**：

```json
{
  "id": "4"
}
```

**响应示例**：

```json
{
  "success": true,
  "code": "200",
  "message": "success"
}
```

**错误码**：

| 错误码 | 说明 |
|--------|------|
| 20050 | 角色不存在 |
| 20052 | 该角色下存在用户，无法删除 |

---

### 6. 分配角色给用户

- **接口地址**：`POST /admin/role/assign`
- **接口描述**：为用户分配角色
- **权限要求**：admin 角色

**请求参数**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| userUuid | String | 是 | 用户UUID |
| roleId | String | 是 | 角色ID |

**请求示例**：

```json
{
  "userUuid": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "roleId": "2"
}
```

**响应示例**：

```json
{
  "success": true,
  "code": "200",
  "message": "success"
}
```

**错误码**：

| 错误码 | 说明 |
|--------|------|
| 20053 | 该角色已分配给用户 |

---

### 7. 移除用户角色

- **接口地址**：`POST /admin/role/remove`
- **接口描述**：移除用户的角色
- **权限要求**：admin 角色

**请求参数**：

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| userUuid | String | 是 | 用户UUID |
| roleId | String | 是 | 角色ID |

**请求示例**：

```json
{
  "userUuid": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
  "roleId": "2"
}
```

**响应示例**：

```json
{
  "success": true,
  "code": "200",
  "message": "success"
}
```

**错误码**：

| 错误码 | 说明 |
|--------|------|
| 20054 | 该角色未分配给用户 |

---

## 三、通用响应结构

### Result 响应

```json
{
  "success": true,
  "code": "200",
  "message": "success",
  "data": {}
}
```

### PageResult 响应

```json
{
  "success": true,
  "code": "200",
  "message": "success",
  "total": 100,
  "current": 1,
  "size": 10,
  "pages": 10,
  "data": []
}
```

### 错误响应

```json
{
  "success": false,
  "code": "20040",
  "message": "用户不存在"
}
```

---

## 四、错误码汇总

| 错误码 | 说明 |
|--------|------|
| 10000 | 系统错误 |
| 10001 | 参数错误 |
| 10004 | 无访问权限 |
| 10007 | 权限不足 |
| 20040 | 用户不存在 |
| 20041 | 用户名已存在 |
| 20042 | 邮箱已存在 |
| 20043 | 参数错误 |
| 20050 | 角色不存在 |
| 20051 | 角色标识已存在 |
| 20052 | 该角色下存在用户，无法删除 |
| 20053 | 该角色已分配给用户 |
| 20054 | 该角色未分配给用户 |
