-- 文件表
CREATE TABLE IF NOT EXISTS `file` (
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
    `created_at`     DATETIME     NOT NULL DEFAULT (DATETIME('now')),
    `updated_at`     DATETIME     NOT NULL DEFAULT (DATETIME('now')),
    `deleted_at`     DATETIME     NULL DEFAULT NULL,
    FOREIGN KEY (`folder_id`) REFERENCES `folder`(`id`),
    FOREIGN KEY (`user_id`)   REFERENCES `user`(`id`)
);
