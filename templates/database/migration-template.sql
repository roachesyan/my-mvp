-- Flyway 迁移脚本模板
--
-- 使用说明：
-- 1. 复制此模板到 resources/db/migration/ 目录
-- 2. 重命名为 V{下一个版本号}__{描述}.sql
-- 3. 每张表必须包含标准审计字段
-- 4. 已执行的脚本禁止修改

-- V{N}__create_{table_name}.sql

CREATE TABLE `{table_name}` (
    -- 主键
    `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',

    -- TODO: 业务字段

    -- 标准审计字段（每表必须）
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted_at` DATETIME NULL DEFAULT NULL COMMENT '删除时间(软删除)',
    `created_by` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '创建人ID',
    `updated_by` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '更新人ID',

    PRIMARY KEY (`id`)
    -- TODO: 添加唯一索引和普通索引
    -- UNIQUE KEY `uk_field` (`field`),
    -- KEY `idx_field` (`field`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='{表描述}';
