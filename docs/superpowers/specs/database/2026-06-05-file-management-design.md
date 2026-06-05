# 数据库设计规格 — 图片素材库 CMS

> 项目: my-mvp | 日期: 2026-06-05 | 状态: 待审查

## 1. 概述

- **数据库**: SQLite（文件: `backend/data/my-mvp.db`，自动创建）
- **ORM**: MyBatis-Plus（需配置 SQLite 方言）
- **迁移工具**: Flyway
- **字符集**: SQLite 默认 UTF-8

### SQLite 注意事项

- 不支持 `BIGINT UNSIGNED`，统一使用 `INTEGER`
- 不支持 `ON UPDATE CURRENT_TIMESTAMP`，`updated_at` 由代码层维护
- 并发写入有限，MVP 单机场景足够
- 主键使用 `AUTOINCREMENT`

## 2. 表结构

### 2.1 user（用户表）

```sql
CREATE TABLE `user` (
    `id`         INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
    `username`   VARCHAR(50)  NOT NULL UNIQUE,
    `password`   VARCHAR(255) NOT NULL,
    `nickname`   VARCHAR(100),
    `role`       VARCHAR(20)  NOT NULL DEFAULT 'USER',
    `avatar`     VARCHAR(500),
    `status`     INTEGER      NOT NULL DEFAULT 1,
    `created_at` DATETIME     NOT NULL,
    `updated_at` DATETIME     NOT NULL,
    `deleted_at` DATETIME     NULL DEFAULT NULL
);
```

| 字段 | 说明 |
|------|------|
| id | 主键 |
| username | 用户名，唯一 |
| password | BCrypt 加密 |
| nickname | 昵称 |
| role | 角色：ADMIN / USER，第一个注册用户自动为 ADMIN |
| avatar | 头像路径 |
| status | 状态：0-禁用 1-启用 |
| created_at | 创建时间 |
| updated_at | 更新时间 |
| deleted_at | 软删除时间 |

### 2.2 folder（文件夹表）

```sql
CREATE TABLE `folder` (
    `id`         INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
    `parent_id`  INTEGER NULL,
    `name`       VARCHAR(255) NOT NULL,
    `user_id`    INTEGER      NOT NULL,
    `created_at` DATETIME     NOT NULL,
    `updated_at` DATETIME     NOT NULL,
    FOREIGN KEY (`parent_id`) REFERENCES `folder`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`user_id`)   REFERENCES `user`(`id`)
);
```

| 字段 | 说明 |
|------|------|
| id | 主键 |
| parent_id | 父文件夹 ID，NULL 表示根目录 |
| name | 文件夹名称 |
| user_id | 创建者 |
| created_at | 创建时间 |
| updated_at | 更新时间 |

### 2.3 file（文件表）

```sql
CREATE TABLE `file` (
    `id`             INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
    `folder_id`      INTEGER      NULL,
    `user_id`        INTEGER      NOT NULL,
    `original_name`  VARCHAR(255) NOT NULL,
    `stored_name`    VARCHAR(255) NOT NULL,
    `file_path`      VARCHAR(500) NOT NULL,
    `thumbnail_path` VARCHAR(500),
    `file_size`      INTEGER      NOT NULL,
    `mime_type`      VARCHAR(100) NOT NULL,
    `width`          INTEGER,
    `height`         INTEGER,
    `status`         INTEGER      NOT NULL DEFAULT 1,
    `created_at`     DATETIME     NOT NULL,
    `updated_at`     DATETIME     NOT NULL,
    `deleted_at`     DATETIME     NULL DEFAULT NULL,
    FOREIGN KEY (`folder_id`) REFERENCES `folder`(`id`),
    FOREIGN KEY (`user_id`)   REFERENCES `user`(`id`)
);
```

| 字段 | 说明 |
|------|------|
| id | 主键 |
| folder_id | 所属文件夹，NULL 表示根目录 |
| user_id | 上传者 |
| original_name | 原始文件名 |
| stored_name | 存储文件名（UUID） |
| file_path | 存储相对路径 |
| thumbnail_path | 缩略图路径 |
| file_size | 文件大小（字节） |
| mime_type | MIME 类型 |
| width | 图片宽度 |
| height | 图片高度 |
| status | 0-回收站 1-正常 |
| created_at | 创建时间 |
| updated_at | 更新时间 |
| deleted_at | 软删除时间（回收站标记） |

### 2.4 operation_log（操作日志表）

```sql
CREATE TABLE `operation_log` (
    `id`          INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
    `user_id`     INTEGER      NOT NULL,
    `action`      VARCHAR(50)  NOT NULL,
    `target_type` VARCHAR(20)  NOT NULL,
    `target_id`   INTEGER,
    `detail`      TEXT,
    `ip`          VARCHAR(50),
    `created_at`  DATETIME     NOT NULL,
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`)
);
```

| 字段 | 说明 |
|------|------|
| id | 主键 |
| user_id | 操作人 |
| action | 操作类型：UPLOAD / DELETE / MOVE / DOWNLOAD / LOGIN / CREATE / UPDATE 等 |
| target_type | 对象类型：FILE / FOLDER / USER |
| target_id | 对象 ID |
| detail | 操作详情 JSON |
| ip | IP 地址 |
| created_at | 操作时间 |

## 3. 索引设计

```sql
-- user 表
CREATE UNIQUE INDEX idx_user_username ON `user`(`username`);
CREATE INDEX idx_user_status ON `user`(`status`);

-- folder 表
CREATE INDEX idx_folder_parent ON `folder`(`parent_id`);
CREATE INDEX idx_folder_user ON `folder`(`user_id`);

-- file 表
CREATE INDEX idx_file_folder ON `file`(`folder_id`);
CREATE INDEX idx_file_user ON `file`(`user_id`);
CREATE INDEX idx_file_status ON `file`(`status`);
CREATE INDEX idx_file_deleted ON `file`(`deleted_at`);

-- operation_log 表
CREATE INDEX idx_log_user ON `operation_log`(`user_id`);
CREATE INDEX idx_log_action ON `operation_log`(`action`);
CREATE INDEX idx_log_created ON `operation_log`(`created_at`);
```

## 4. 设计决策

| 决策 | 方案 | 理由 |
|------|------|------|
| 文件夹层级 | 邻接表（parent_id） | MVP 层级不深，查询用代码层拼装即可 |
| 文件存储路径 | `uploads/{userId}/{year}/{month}/{uuid}.{ext}` | 按用户和日期分目录，避免单目录文件过多 |
| 回收站实现 | file 表 status 字段标记 | 无需额外表，查询简单 |
| 缩略图 | 上传时生成，存 `uploads/thumbnails/` | 避免实时生成的性能开销 |
| 缩略图尺寸 | 统一 200x200 | 够用且一致 |
| `updated_at` 维护 | MyBatis-Plus MetaObjectHandler 自动填充 | SQLite 不支持 ON UPDATE CURRENT_TIMESTAMP |
| 软删除 | `deleted_at` 字段 + `@TableLogic` | 统一规范 |
