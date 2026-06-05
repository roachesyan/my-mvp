# 详细设计规格 — 图片素材库 CMS

> 项目: my-mvp | 日期: 2026-06-05 | 状态: 待审查

## 1. 认证模块

### 1.1 注册流程

1. 前端提交 `{ username, password, nickname }`
2. 后端校验：
   - username: 3-50 字符，字母数字下划线
   - password: 6-50 字符
   - nickname: 可选，最长 100 字符
3. 校验用户名唯一性 → BCrypt 加密密码 → 插入 user 表
4. 默认角色为 USER；若 user 表记录数为 0，则设为 ADMIN（系统初始管理员）
5. 返回用户信息（不含密码）

### 1.2 登录流程

1. 前端提交 `{ username, password }`
2. 后端查询用户（未删除、未禁用）→ BCrypt 校验密码
3. 生成 JWT，载荷: `{ userId, username, role }`
4. 返回 `{ token, user: { id, username, nickname, role, avatar } }`
5. 记录操作日志（LOGIN）

### 1.3 权限控制

- `@PreAuthorize("hasRole('ADMIN')")` 标注管理员接口
- 普通用户只能操作自己的文件（Service 层校验 userId）
- 管理员可操作所有资源

## 2. 文件上传模块

### 2.1 上传校验

- **允许的文件类型**: jpg, jpeg, png, gif, webp, bmp
- **单文件大小上限**: 10MB
- **单次上传数量上限**: 20 个文件

### 2.2 上传流程

```
前端 (FormData, multipart/form-data)
  → Controller 接收 MultipartFile[]
    → 逐个处理:
      1. 校验文件类型和大小
      2. 生成 UUID 存储文件名
      3. 存储到 uploads/{userId}/{year}/{month}/{uuid}.{ext}
      4. Thumbnailator 生成 200x200 缩略图 → uploads/thumbnails/{uuid}.{ext}
      5. 读取图片宽高
      6. 写入 file 表
    → 返回上传结果列表
```

### 2.3 批量上传（前端）

- 维护上传队列，同时最多 **3 个并发**
- 每个文件独立进度条（基于 axios `onUploadProgress`）
- 支持单文件取消（AbortController）
- 全部完成后自动刷新文件列表
- 拖拽上传区域（Ant Design Upload.Dragger 或 react-dropzone）

## 3. 图片浏览与管理

### 3.1 文件列表

- **网格视图**: 缩略图卡片，每行自适应数量，悬浮显示文件名和操作按钮
- **列表视图**: 表格行，显示缩略图、文件名、大小、尺寸、上传时间、操作
- **分页**: 默认每页 20 条，可选 20/40/60
- **排序**: 按上传时间（默认倒序）/ 文件名 / 文件大小，升序/降序切换

### 3.2 文件夹操作

- 左侧边栏展示当前用户的文件夹树（懒加载展开）
- 点击文件夹 → 过滤该文件夹下的文件
- 点击"全部文件" → 显示根目录文件
- 新建文件夹：输入名称，父文件夹默认为当前目录
- 重命名文件夹：弹窗输入新名称
- 删除文件夹：确认弹窗 → 其下所有文件移入回收站 → 子文件夹递归删除

### 3.3 图片预览

- 点击图片 → Ant Design Image 预览大图
- 预览中显示右侧面板：文件名、大小、尺寸、MIME 类型、上传时间、上传者
- 支持左右翻页浏览当前列表中的图片

### 3.4 移动文件

- 选中一个或多个文件 → 点击"移动" → 弹出文件夹选择树
- 选择目标文件夹 → 确认 → 更新 file 表 folder_id

### 3.5 文件选择

- 支持单选和多选（Shift/Ctrl + 点击）
- 选中状态高亮，顶部显示批量操作按钮（移动、删除）

## 4. 回收站模块

### 4.1 回收站机制

- 删除文件 → `status` 改为 0，记录 `deleted_at` = 当前时间
- 文件仍保留在磁盘，但前端只在回收站页面展示
- 回收站列表显示：文件名缩略图、原路径、删除时间、剩余天数

### 4.2 回收站操作

- **恢复**: `status` 改回 1，清空 `deleted_at`；若原文件夹已不存在则恢复到根目录（folder_id = NULL）
- **永久删除**: 删除数据库记录 + 删除磁盘文件 + 删除缩略图
- **清空回收站**: 批量永久删除所有已标记文件

### 4.3 自动清理

- 超过 30 天的回收站文件自动清理
- 实现：`@Scheduled` 定时任务，每天凌晨执行一次
- 启动时也执行一次检查

## 5. 用户管理模块（管理员）

### 5.1 用户列表

- 分页列表，每页 20 条
- 搜索：按用户名或昵称模糊搜索
- 显示列：头像、用户名、昵称、角色、状态、文件数、存储用量、注册时间

### 5.2 用户操作

- **编辑**: 修改昵称、角色（ADMIN/USER 切换）、状态（启用/禁用）
- **删除**: 软删除，该用户文件保留但 user_id 标记为无主
- **禁用**: status 设为 0，JWT 校验时拒绝，已登录用户下次请求时踢出

## 6. 操作日志模块

### 6.1 记录内容

| 字段 | 值 |
|------|---|
| user_id | 当前登录用户 |
| action | 操作类型 |
| target_type | FILE / FOLDER / USER |
| target_id | 操作对象 ID |
| detail | JSON 详情 |
| ip | 请求 IP |

### 6.2 记录时机（AOP 切面）

| action | target_type | 触发点 |
|--------|------------|--------|
| LOGIN | USER | 登录成功 |
| UPLOAD | FILE | 文件上传成功 |
| DOWNLOAD | FILE | 文件下载 |
| DELETE | FILE | 文件删除（移入回收站） |
| MOVE | FILE | 文件移动 |
| PERMANENT_DELETE | FILE | 永久删除 |
| RESTORE | FILE | 回收站恢复 |
| CREATE | FOLDER | 创建文件夹 |
| RENAME | FOLDER | 重命名文件夹 |
| DELETE | FOLDER | 删除文件夹 |
| CREATE | USER | 创建用户（注册） |
| UPDATE | USER | 编辑用户信息 |
| DELETE | USER | 删除用户 |

### 6.3 查询

- 仅管理员可见
- 分页列表，每页 20 条
- 筛选：按操作类型、时间范围
- 排序：按操作时间倒序（默认）

## 7. 仪表盘模块

### 7.1 统计数据

通过单次查询聚合返回：

- 总文件数
- 总存储用量（格式化为 KB/MB/GB）
- 今日上传数
- 今日新增用户数（管理员可见）
- 存储用量 TOP 5 用户（管理员可见）

## 8. 前端组件结构

```
src/
  pages/
    Login/
      index.tsx
    Register/
      index.tsx
    Layout/
      index.tsx               — 主布局
      Sidebar.tsx             — 侧边栏导航 + 文件夹树
      Header.tsx              — 顶栏（用户信息、登出）
    Dashboard/
      index.tsx               — 仪表盘
      StatsCard.tsx           — 统计卡片
      UsageChart.tsx          — 存储用量图表
    Files/
      index.tsx               — 图片管理主页面
      FileGrid.tsx            — 网格视图
      FileList.tsx            — 列表视图
      FilePreview.tsx         — 预览弹窗 + 详情面板
      UploadModal.tsx         — 上传弹窗（拖拽 + 进度条）
      MoveModal.tsx           — 移动文件弹窗（文件夹选择树）
      FileToolbar.tsx         — 工具栏（视图切换、排序、上传按钮）
    Trash/
      index.tsx               — 回收站
    Users/
      index.tsx               — 用户管理（管理员）
      UserForm.tsx            — 用户编辑弹窗
    Logs/
      index.tsx               — 操作日志（管理员）
  services/
    api.ts                    — axios 实例 + 拦截器
    authApi.ts                — 认证 API
    fileApi.ts                — 文件 API
    folderApi.ts              — 文件夹 API
    userApi.ts                — 用户 API
    logApi.ts                 — 日志 API
    dashboardApi.ts           — 仪表盘 API
  store/
    index.ts                  — Redux store 配置
    authSlice.ts              — 认证状态
    fileSlice.ts              — 文件状态
    folderSlice.ts            — 文件夹状态
    uploadSlice.ts            — 上传状态
    uiSlice.ts                — UI 状态
  types/
    auth.ts
    file.ts
    folder.ts
    user.ts
    log.ts
    api.ts                    — ApiResponse 等公共类型
  router/
    index.tsx                 — 路由配置 + 路由守卫
  components/
    ProtectedRoute.tsx        — 路由守卫（认证 + 角色）
    Pagination.tsx            — 分页组件
```

## 9. 错误码设计

| 错误码 | HTTP 状态码 | 说明 |
|--------|-----------|------|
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

## 10. Flyway 迁移计划

| 版本 | 文件名 | 内容 |
|------|--------|------|
| V1 | V1__create_user_table.sql | 用户表 |
| V2 | V2__create_folder_table.sql | 文件夹表 |
| V3 | V3__create_file_table.sql | 文件表 |
| V4 | V4__create_operation_log_table.sql | 操作日志表 |
| V5 | V5__create_indexes.sql | 索引 |
