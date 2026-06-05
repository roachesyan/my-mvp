-- 操作日志表
CREATE TABLE IF NOT EXISTS `operation_log` (
    `id`          INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
    `user_id`     INTEGER      NOT NULL,
    `action`      VARCHAR(50)  NOT NULL,
    `target_type` VARCHAR(20)  NOT NULL,
    `target_id`   INTEGER,
    `detail`      TEXT,
    `ip`          VARCHAR(50),
    `created_at`  DATETIME     NOT NULL DEFAULT (DATETIME('now')),
    FOREIGN KEY (`user_id`) REFERENCES `user`(`id`)
);
