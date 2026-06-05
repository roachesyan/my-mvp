-- user 表索引
CREATE INDEX IF NOT EXISTS idx_user_status ON `user`(`status`);

-- folder 表索引
CREATE INDEX IF NOT EXISTS idx_folder_parent ON `folder`(`parent_id`);
CREATE INDEX IF NOT EXISTS idx_folder_user ON `folder`(`user_id`);

-- file 表索引
CREATE INDEX IF NOT EXISTS idx_file_folder ON `file`(`folder_id`);
CREATE INDEX IF NOT EXISTS idx_file_user ON `file`(`user_id`);
CREATE INDEX IF NOT EXISTS idx_file_status ON `file`(`status`);
CREATE INDEX IF NOT EXISTS idx_file_deleted ON `file`(`deleted_at`);

-- operation_log 表索引
CREATE INDEX IF NOT EXISTS idx_log_user ON `operation_log`(`user_id`);
CREATE INDEX IF NOT EXISTS idx_log_action ON `operation_log`(`action`);
CREATE INDEX IF NOT EXISTS idx_log_created ON `operation_log`(`created_at`);
