-- Idempotent migration: remember each user's last active web role.
-- Safe to run multiple times on MySQL 8+.

DROP PROCEDURE IF EXISTS eduvault_migrate_011;
DELIMITER //
CREATE PROCEDURE eduvault_migrate_011()
BEGIN
    DECLARE v_schema VARCHAR(128);
    SET v_schema = DATABASE();

    IF NOT EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = v_schema AND TABLE_NAME = 'users' AND COLUMN_NAME = 'last_role'
    ) THEN
        ALTER TABLE users ADD COLUMN last_role VARCHAR(30) NULL DEFAULT NULL AFTER last_login_at;
    END IF;
END //
DELIMITER ;

CALL eduvault_migrate_011();
DROP PROCEDURE IF EXISTS eduvault_migrate_011;
