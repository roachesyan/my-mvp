-- 文件夹表
CREATE TABLE IF NOT EXISTS `folder` (
    `id`         INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
    `parent_id`  INTEGER NULL,
    `name`       VARCHAR(255) NOT NULL,
    `user_id`    INTEGER      NOT NULL,
    `created_at` DATETIME     NOT NULL DEFAULT (DATETIME('now')),
    `updated_at` DATETIME     NOT NULL DEFAULT (DATETIME('now')),
    FOREIGN KEY (`parent_id`) REFERENCES `folder`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`user_id`)   REFERENCES `user`(`id`)
);
