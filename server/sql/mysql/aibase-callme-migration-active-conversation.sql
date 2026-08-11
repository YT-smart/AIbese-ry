-- Incremental migration for databases that already imported aibase-callme.sql.
-- Run with the CallMe database selected (DATABASE() must be non-NULL).
--
-- The unique index intentionally fails if duplicate active rows already exist;
-- resolve those rows first instead of silently dropping conversation history.
-- This script is safe to run repeatedly: each object is added only when absent.
-- If an object exists with a different definition, reconcile it manually before
-- running this migration.

SET @callme_column_exists = (
    SELECT COUNT(*)
    FROM information_schema.columns
    WHERE table_schema = DATABASE()
      AND table_name = 'callme_conversation'
      AND column_name = 'active_user_contact_key'
);
SET @callme_sql = IF(
    @callme_column_exists = 0,
    'ALTER TABLE `callme_conversation` ADD COLUMN `active_user_contact_key` varchar(64) GENERATED ALWAYS AS (IF(`deleted` = b''0'' AND `status` = 0, CONCAT(`user_id`, ''':'', `contact_id`), NULL)) STORED',
    'SELECT 1'
);
PREPARE callme_stmt FROM @callme_sql;
EXECUTE callme_stmt;
DEALLOCATE PREPARE callme_stmt;

SET @callme_index_exists = (
    SELECT COUNT(*)
    FROM information_schema.statistics
    WHERE table_schema = DATABASE()
      AND table_name = 'callme_conversation'
      AND index_name = 'uk_callme_conversation_active'
);
SET @callme_sql = IF(
    @callme_index_exists = 0,
    'ALTER TABLE `callme_conversation` ADD UNIQUE KEY `uk_callme_conversation_active` (`tenant_id`, `active_user_contact_key`)',
    'SELECT 1'
);
PREPARE callme_stmt FROM @callme_sql;
EXECUTE callme_stmt;
DEALLOCATE PREPARE callme_stmt;
