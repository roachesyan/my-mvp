# API 设计规格 — 图片素材库 CMS

> 项目: my-mvp | 日期: 2026-06-05 | 状态: 待审查

## 1. 通用约定

### 1.1 基础信息

- 基路径: `/api`
- Content-Type: `application/json`（文件上传除外）
- 认证方式: `Authorization: Bearer <token>`

### 1.2 统一响应格式

**成功响应**：

```json
{
  "success": true,
  "data": {},
  "message": "操作成功",
  "timestamp": "2026-06-05T10:00:00"
}
```

**失败响应**：

```json
{
  "success": false,
  "error": {
    "code": "AUTH_001",
    "message": "未登录"
  },
  "timestamp": "2026-06-05T10:00:00"
}
```

### 1.3 分页参数

- `page`: 页码，从 1 开始，默认 1
- `size`: 每页条数，默认 20
- 分页响应格式：

```json
{
  "success": true,
  "data": {
    "list": [],
    "total": 100,
    "page": 1,
    "size": 20,
    "totalPages": 5
  }
}
```

### 1.4 错误码一览

| 错误码 | HTTP | 说明 |
|--------|------|------|
| SYS_001 | 500 | 内部错误 |
| SYS_003 | 403 | 权限不足 |
| AUTH_001 | 401 | 未登录 |
| AUTH_002 | 401 | Token 过期 |
| AUTH_003 | 400 | 用户名或密码错误 |
| USER_001 | 409 | 用户名已存在 |
| USER_002 | 404 | 用户不存在 |
| FILE_001 | 404 | 文件不存在 |
| FILE_002 | 400 | 文件类型不支持 |
| FILE_003 | 400 | 文件超限 |
| FILE_004 | 400 | 上传文件为空 |
| FOLDER_001 | 404 | 文件夹不存在 |
| FOLDER_002 | 409 | 文件夹名称重复 |
| TRASH_001 | 404 | 回收站文件不存在 |

---

## 2. 认证接口

### POST /api/auth/register

注册新用户。

**请求**：

```json
{
  "username": "admin",
  "password": "123456",
  "nickname": "管理员"
}
```

| 字段 | 类型 | 必填 | 校验规则 |
|------|------|------|----------|
| username | string | 是 | 3-50 字符，仅字母数字下划线 |
| password | string | 是 | 6-50 字符 |
| nickname | string | 否 | 最长 100 字符 |

**成功响应** `200`：

```json
{
  "success": true,
  "data": {
    "id": 1,
    "username": "admin",
    "nickname": "管理员",
    "role": "ADMIN"
  },
  "message": "注册成功"
}
```

**失败**：USER_001（用户名已存在）

---

### POST /api/auth/login

用户登录。

**请求**：

```json
{
  "username": "admin",
  "password": "123456"
}
```

**成功响应** `200`：

```json
{
  "success": true,
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "user": {
      "id": 1,
      "username": "admin",
      "nickname": "管理员",
      "role": "ADMIN",
      "avatar": null
    }
  },
  "message": "登录成功"
}
```

**失败**：AUTH_003（用户名或密码错误）

---

### GET /api/auth/me

获取当前登录用户信息。需认证。

**成功响应** `200`：

```json
{
  "success": true,
  "data": {
    "id": 1,
    "username": "admin",
    "nickname": "管理员",
    "role": "ADMIN",
    "avatar": null,
    "status": 1,
    "createdAt": "2026-06-05T10:00:00"
  }
}
```

---

## 3. 用户管理接口

> 以下接口仅管理员可访问。

### GET /api/users

用户列表（分页）。

**查询参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码，默认 1 |
| size | int | 否 | 每页条数，默认 20 |
| keyword | string | 否 | 按用户名或昵称模糊搜索 |

**成功响应** `200`：

```json
{
  "success": true,
  "data": {
    "list": [
      {
        "id": 1,
        "username": "admin",
        "nickname": "管理员",
        "role": "ADMIN",
        "status": 1,
        "avatar": null,
        "fileCount": 10,
        "storageUsed": 1048576,
        "createdAt": "2026-06-05T10:00:00"
      }
    ],
    "total": 1,
    "page": 1,
    "size": 20,
    "totalPages": 1
  }
}
```

---

### PUT /api/users/:id

编辑用户信息。

**请求**：

```json
{
  "nickname": "新昵称",
  "role": "USER",
  "status": 1
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| nickname | string | 否 | 昵称 |
| role | string | 否 | ADMIN / USER |
| status | int | 否 | 0-禁用 1-启用 |

**成功响应** `200`：

```json
{
  "success": true,
  "data": {
    "id": 2,
    "username": "user1",
    "nickname": "新昵称",
    "role": "USER",
    "status": 1
  },
  "message": "更新成功"
}
```

**失败**：USER_002（用户不存在）、SYS_003（非管理员）

---

### DELETE /api/users/:id

删除用户（软删除）。

**成功响应** `200`：

```json
{
  "success": true,
  "message": "删除成功"
}
```

**失败**：USER_002（用户不存在）

---

## 4. 文件夹接口

### GET /api/folders

获取当前用户的文件夹列表（平铺，前端组装树）。

**查询参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| parentId | int | 否 | 父文件夹 ID，不传则返回所有文件夹 |

**成功响应** `200`：

```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "parentId": null,
      "name": "风景",
      "userId": 1,
      "createdAt": "2026-06-05T10:00:00"
    },
    {
      "id": 2,
      "parentId": 1,
      "name": "日落",
      "userId": 1,
      "createdAt": "2026-06-05T10:00:00"
    }
  ]
}
```

---

### POST /api/folders

创建文件夹。

**请求**：

```json
{
  "name": "风景",
  "parentId": null
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| name | string | 是 | 最长 255 字符 |
| parentId | int | 否 | 父文件夹 ID，null 表示根目录 |

**成功响应** `200`：

```json
{
  "success": true,
  "data": {
    "id": 1,
    "parentId": null,
    "name": "风景",
    "userId": 1,
    "createdAt": "2026-06-05T10:00:00"
  },
  "message": "创建成功"
}
```

**失败**：FOLDER_001（父文件夹不存在）、FOLDER_002（同层级名称重复）

---

### PUT /api/folders/:id

重命名文件夹。

**请求**：

```json
{
  "name": "新名称"
}
```

**成功响应** `200`：

```json
{
  "success": true,
  "data": {
    "id": 1,
    "parentId": null,
    "name": "新名称",
    "userId": 1,
    "createdAt": "2026-06-05T10:00:00",
    "updatedAt": "2026-06-05T12:00:00"
  },
  "message": "重命名成功"
}
```

**失败**：FOLDER_001（文件夹不存在）、FOLDER_002（同层级名称重复）

---

### DELETE /api/folders/:id

删除文件夹及其子内容（文件移入回收站，子文件夹递归删除）。

**成功响应** `200`：

```json
{
  "success": true,
  "message": "删除成功"
}
```

**失败**：FOLDER_001（文件夹不存在）

---

## 5. 文件接口

### GET /api/files

文件列表（分页）。

**查询参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码，默认 1 |
| size | int | 否 | 每页条数，默认 20 |
| folderId | int | 否 | 文件夹 ID，不传或 null 表示根目录 |
| sort | string | 否 | 排序字段：createdAt / originalName / fileSize，默认 createdAt |
| order | string | 否 | asc / desc，默认 desc |

**成功响应** `200`：

```json
{
  "success": true,
  "data": {
    "list": [
      {
        "id": 1,
        "folderId": null,
        "originalName": "sunset.jpg",
        "thumbnailPath": "/uploads/thumbnails/uuid1.jpg",
        "filePath": "/uploads/1/2026/06/uuid1.jpg",
        "fileSize": 1048576,
        "mimeType": "image/jpeg",
        "width": 1920,
        "height": 1080,
        "userId": 1,
        "createdAt": "2026-06-05T10:00:00"
      }
    ],
    "total": 1,
    "page": 1,
    "size": 20,
    "totalPages": 1
  }
}
```

---

### POST /api/files/upload

上传文件（multipart）。

**请求**：`Content-Type: multipart/form-data`

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| files | File[] | 是 | 图片文件，最多 20 个，单个最大 10MB |
| folderId | int | 否 | 目标文件夹 ID |

**成功响应** `200`：

```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "originalName": "sunset.jpg",
      "thumbnailPath": "/uploads/thumbnails/uuid1.jpg",
      "fileSize": 1048576,
      "mimeType": "image/jpeg",
      "width": 1920,
      "height": 1080
    }
  ],
  "message": "上传成功"
}
```

**失败**：FILE_002（文件类型不支持）、FILE_003（文件超限）、FILE_004（上传文件为空）、FOLDER_001（目标文件夹不存在）

---

### PUT /api/files/:id/move

移动文件到指定文件夹。

**请求**：

```json
{
  "folderId": 2
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| folderId | int | 否 | 目标文件夹 ID，null 移到根目录 |

**成功响应** `200`：

```json
{
  "success": true,
  "message": "移动成功"
}
```

**失败**：FILE_001（文件不存在）、FOLDER_001（目标文件夹不存在）

---

### DELETE /api/files/:id

删除文件（移入回收站）。

**成功响应** `200`：

```json
{
  "success": true,
  "message": "已移入回收站"
}
```

**失败**：FILE_001（文件不存在）

---

### GET /api/files/:id/download

下载文件。返回文件二进制流。

**响应**：`Content-Type: image/jpeg`（对应 MIME 类型）

```
Content-Disposition: attachment; filename="sunset.jpg"
```

**失败**：FILE_001（文件不存在）

---

## 6. 回收站接口

### GET /api/trash

回收站文件列表（分页）。

**查询参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码，默认 1 |
| size | int | 否 | 每页条数，默认 20 |

**成功响应** `200`：

```json
{
  "success": true,
  "data": {
    "list": [
      {
        "id": 1,
        "originalName": "sunset.jpg",
        "thumbnailPath": "/uploads/thumbnails/uuid1.jpg",
        "fileSize": 1048576,
        "deletedAt": "2026-06-05T15:00:00",
        "remainDays": 25
      }
    ],
    "total": 1,
    "page": 1,
    "size": 20,
    "totalPages": 1
  }
}
```

---

### POST /api/trash/:id/restore

恢复文件（从回收站还原）。

**成功响应** `200`：

```json
{
  "success": true,
  "message": "恢复成功"
}
```

**失败**：TRASH_001（回收站文件不存在）

---

### DELETE /api/trash/:id

永久删除文件。

**成功响应** `200`：

```json
{
  "success": true,
  "message": "已永久删除"
}
```

**失败**：TRASH_001（回收站文件不存在）

---

### DELETE /api/trash

清空回收站。

**成功响应** `200`：

```json
{
  "success": true,
  "message": "回收站已清空"
}
```

---

## 7. 操作日志接口

> 仅管理员可访问。

### GET /api/logs

操作日志列表（分页）。

**查询参数**：

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 否 | 页码，默认 1 |
| size | int | 否 | 每页条数，默认 20 |
| action | string | 否 | 按操作类型筛选 |
| startDate | string | 否 | 开始时间，格式 yyyy-MM-dd |
| endDate | string | 否 | 结束时间，格式 yyyy-MM-dd |

**成功响应** `200`：

```json
{
  "success": true,
  "data": {
    "list": [
      {
        "id": 1,
        "userId": 1,
        "username": "admin",
        "action": "UPLOAD",
        "targetType": "FILE",
        "targetId": 5,
        "detail": "{\"fileName\":\"sunset.jpg\",\"fileSize\":1048576}",
        "ip": "192.168.1.1",
        "createdAt": "2026-06-05T10:00:00"
      }
    ],
    "total": 50,
    "page": 1,
    "size": 20,
    "totalPages": 3
  }
}
```

---

## 8. 仪表盘接口

### GET /api/dashboard/stats

获取仪表盘统计数据。

**成功响应** `200`：

```json
{
  "success": true,
  "data": {
    "totalFiles": 120,
    "totalStorage": 524288000,
    "todayUploads": 5,
    "todayNewUsers": 1,
    "topUsers": [
      {
        "userId": 1,
        "username": "admin",
        "nickname": "管理员",
        "fileCount": 80,
        "storageUsed": 314572800
      }
    ]
  }
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| totalFiles | int | 总文件数 |
| totalStorage | long | 总存储用量（字节） |
| todayUploads | int | 今日上传数 |
| todayNewUsers | int | 今日新增用户数（仅管理员可见） |
| topUsers | array | 存储用量 TOP 5 用户（仅管理员可见，普通用户返回 null） |
