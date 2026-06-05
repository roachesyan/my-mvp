# 架构设计规格 — 图片素材库 CMS

> 项目: my-mvp | 日期: 2026-06-05 | 状态: 待审查

## 1. 系统架构

```
┌─────────────────────────────────────────────┐
│               前端 (React + Ant Design)      │
│  ┌──────────┐ ┌──────────┐ ┌──────────────┐ │
│  │ 登录/注册 │ │ 图片管理  │ │ 用户管理(管理员)│ │
│  └──────────┘ └──────────┘ └──────────────┘ │
│  ┌──────────┐ ┌──────────┐ ┌──────────────┐ │
│  │ 回收站   │ │ 操作日志  │ │ 上传/下载     │ │
│  └──────────┘ └──────────┘ └──────────────┘ │
└──────────────────┬──────────────────────────┘
                   │ REST API (JWT)
┌──────────────────▼──────────────────────────┐
│            后端 (Spring Boot 3)               │
│  ┌────────────┐  ┌────────────┐             │
│  │ Controller │→│  Service   │             │
│  │   (接口层)  │  │  (业务层)   │             │
│  └────────────┘  └─────┬──────┘             │
│                        │                     │
│              ┌─────────▼──────────┐          │
│              │     Mapper        │          │
│              │   (MyBatis-Plus)   │          │
│              └─────────┬──────────┘          │
│                        │                     │
│  ┌─────────────────────▼──────────────────┐  │
│  │         SQLite (元数据)                  │  │
│  └────────────────────────────────────────┘  │
│                                              │
│  ┌────────────────────────────────────────┐  │
│  │     StorageService → 本地文件系统        │  │
│  │     uploads/   (文件存储)               │  │
│  │     thumbnails/ (缩略图)                │  │
│  └────────────────────────────────────────┘  │
└──────────────────────────────────────────────┘
```

## 2. 技术栈

### 后端

| 技术 | 版本 | 用途 |
|------|------|------|
| Java | 17 | 运行时 |
| Spring Boot | 3.x | Web 框架 |
| MyBatis-Plus | 3.5+ | ORM |
| SQLite | sqlite-jdbc | 数据库 |
| Flyway | — | 数据库迁移 |
| Thumbnailator | 0.4.x | 缩略图生成 |
| JJWT | 0.12.x | JWT 认证 |
| Lombok | — | 减少样板代码 |
| Springdoc OpenAPI | 3.0 | API 文档 |
| Spring Security | — | 认证授权 |

### 前端

| 技术 | 版本 | 用途 |
|------|------|------|
| React | 18.2+ | UI 框架 |
| TypeScript | 5.0+ | 类型安全 |
| Ant Design | 5.x | UI 组件库 |
| Redux Toolkit | 2.x | 状态管理 |
| React Router | 6.x | 路由 |
| Axios | 1.x | HTTP 请求 |
| Vite | 5.x | 构建工具 |
| Tailwind CSS | 3.x | 样式 |

## 3. 后端分层架构

```
controller/          ← REST 接口层
  AuthController
  UserController
  FolderController
  FileController
  TrashController
  LogController
  DashboardController
service/impl/        ← 业务层
  AuthServiceImpl
  UserServiceImpl
  FolderServiceImpl
  FileServiceImpl
  TrashServiceImpl
  LogServiceImpl
  DashboardServiceImpl
  StorageServiceImpl       ← 本地文件存储实现
mapper/              ← 数据访问层
  UserMapper
  FolderMapper
  FileMapper
  OperationLogMapper
entity/              ← 实体类
  User
  Folder
  File
  OperationLog
dto/                 ← 请求对象
  LoginRequest / RegisterRequest
  CreateFolderRequest / RenameFolderRequest
  MoveFileRequest
  UserUpdateRequest
vo/                  ← 响应对象
  UserVO / FileVO / FolderVO / LogVO / StatsVO
common/              ← 公共模块
  ApiResponse
  ErrorCode
  GlobalExceptionHandler
  JwtUtils
  SecurityConfig
config/              ← 配置
  WebMvcConfig       ← 静态资源映射（uploads 目录）
  MyBatisPlusConfig
  FlywayConfig
```

## 4. 存储抽象

```java
public interface StorageService {
    String store(MultipartFile file, String relativePath);
    Resource load(String filePath);
    boolean delete(String filePath);
    String generateThumbnail(String filePath, int width, int height);
}
```

```
StorageService (接口)
  └── LocalFileStorageService   — MVP 实现，存本地磁盘
      └── 后续可扩展 OssStorageService (S3/OSS)
```

文件元数据存 SQLite，文件本身存 `backend/uploads/`。

## 5. 前端路由

```
/login                    — 登录页
/register                 — 注册页
/                         — 主布局（侧边栏 + 内容区）
  /dashboard              — 仪表盘（概览统计）
  /files                  — 图片管理（默认页）
  /files?folderId=1       — 某文件夹下的图片
  /trash                  — 回收站
  /logs                   — 操作日志（管理员）
  /users                  — 用户管理（管理员）
```

## 6. 前端状态管理（Redux Toolkit）

```
store/
  ├── authSlice        — 登录态、用户信息、token
  ├── fileSlice        — 文件列表、当前文件夹、选中状态
  ├── folderSlice      — 文件夹树
  ├── uploadSlice      — 上传队列、进度
  └── uiSlice          — 视图模式（列表/网格）、排序、筛选
```

## 7. API 设计

### 认证

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /api/auth/login | 登录 |
| POST | /api/auth/register | 注册 |
| GET | /api/auth/me | 当前用户信息 |

### 用户管理（管理员）

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/users | 用户列表 |
| PUT | /api/users/:id | 编辑用户 |
| DELETE | /api/users/:id | 删除用户 |

### 文件夹

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/folders | 文件夹列表 |
| POST | /api/folders | 创建文件夹 |
| PUT | /api/folders/:id | 重命名文件夹 |
| DELETE | /api/folders/:id | 删除文件夹 |

### 文件

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/files?folderId=&page=&size= | 文件列表（分页） |
| POST | /api/files/upload | 上传文件（multipart） |
| PUT | /api/files/:id/move | 移动文件 |
| DELETE | /api/files/:id | 删除文件（移入回收站） |
| GET | /api/files/:id/download | 下载文件 |

### 回收站

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/trash?page=&size= | 回收站列表 |
| POST | /api/trash/:id/restore | 恢复文件 |
| DELETE | /api/trash/:id | 永久删除 |
| DELETE | /api/trash | 清空回收站 |

### 操作日志

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/logs?page=&size=&action= | 操作日志（分页、筛选） |

### 仪表盘

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/dashboard/stats | 统计数据 |

## 8. 认证流程

```
1. 用户登录 → 后端验证 → 返回 JWT token
2. 前端存 token 到 localStorage + Redux
3. 每次请求 axios 拦截器自动加 Authorization: Bearer <token>
4. 后端 Security 过滤器校验 token，注入用户上下文
5. token 过期 → 401 → 前端跳转登录页
```

### JWT 配置

- 密钥：环境变量 `JWT_SECRET`
- 有效期：24 小时
- 载荷：`{ userId, username, role }`
