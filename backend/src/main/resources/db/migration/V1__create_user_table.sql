-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
    `id`         INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
    `username`   VARCHAR(50)  NOT NULL UNIQUE,
    `password`   VARCHAR(255) NOT NULL,
    `nickname`   VARCHAR(100),
    `role`       VARCHAR(20)  NOT NULL DEFAULT 'USER',
    `avatar`     VARCHAR(500),
    `status`     INTEGER      NOT NULL DEFAULT 1,
    `created_at` DATETIME     NOT NULL DEFAULT (DATETIME('now')),
    `updated_at` DATETIME     NOT NULL DEFAULT (DATETIME('now')),
    `deleted_at` DATETIME     NULL DEFAULT NULL
);
