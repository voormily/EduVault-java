-- Idempotent migration for Step 5a (courses, program_courses, course_offerings).
-- Safe to run multiple times on MySQL 8+.

CREATE TABLE IF NOT EXISTS course_offerings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    course_id INT NOT NULL,
    term_id INT NOT NULL,
    section VARCHAR(10) NOT NULL DEFAULT 'A',
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_offerings (course_id, term_id, section),
    KEY ix_offerings_status (status),
    CONSTRAINT ck_offering_status CHECK (status IN ('OPEN', 'CLOSED')),
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    FOREIGN KEY (term_id) REFERENCES academic_terms(id) ON DELETE CASCADE
) ENGINE=InnoDB;

DROP PROCEDURE IF EXISTS eduvault_migrate_006;
DELIMITER //
CREATE PROCEDURE eduvault_migrate_006()
BEGIN
    DECLARE v_schema VARCHAR(128);
    SET v_schema = DATABASE();

    -- Make courses.credit_hours nullable
    IF EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = v_schema AND TABLE_NAME = 'courses'
          AND COLUMN_NAME = 'credit_hours' AND IS_NULLABLE = 'NO'
    ) THEN
        ALTER TABLE courses MODIFY COLUMN credit_hours INT NULL DEFAULT NULL;
    END IF;

    -- Add courses.active
    IF NOT EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = v_schema AND TABLE_NAME = 'courses' AND COLUMN_NAME = 'active'
    ) THEN
        ALTER TABLE courses ADD COLUMN active BOOLEAN NOT NULL DEFAULT TRUE AFTER description;
    END IF;

    -- Add courses.created_at
    IF NOT EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = v_schema AND TABLE_NAME = 'courses' AND COLUMN_NAME = 'created_at'
    ) THEN
        ALTER TABLE courses ADD COLUMN created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP AFTER active;
    END IF;

    -- Add ix_courses_active index
    IF NOT EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.STATISTICS
        WHERE TABLE_SCHEMA = v_schema AND TABLE_NAME = 'courses' AND INDEX_NAME = 'ix_courses_active'
    ) THEN
        ALTER TABLE courses ADD KEY ix_courses_active (active);
    END IF;

    -- Add ix_pc_program_year_sem index on program_courses
    IF NOT EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.STATISTICS
        WHERE TABLE_SCHEMA = v_schema AND TABLE_NAME = 'program_courses' AND INDEX_NAME = 'ix_pc_program_year_sem'
    ) THEN
        ALTER TABLE program_courses ADD KEY ix_pc_program_year_sem (program_id, year_level, semester_number);
    END IF;

    -- Widen ck_pc_year to 1..7 if currently 1..6
    IF EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS
        WHERE TABLE_SCHEMA = v_schema AND TABLE_NAME = 'program_courses' AND CONSTRAINT_NAME = 'ck_pc_year'
    ) AND NOT EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.CHECK_CONSTRAINTS
        WHERE CONSTRAINT_SCHEMA = v_schema AND CONSTRAINT_NAME = 'ck_pc_year'
          AND CHECK_CLAUSE LIKE '%7%'
    ) THEN
        ALTER TABLE program_courses DROP CHECK ck_pc_year;
        ALTER TABLE program_courses ADD CONSTRAINT ck_pc_year CHECK (year_level BETWEEN 1 AND 7);
    END IF;

    -- Add course_offerings.status
    IF NOT EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = v_schema AND TABLE_NAME = 'course_offerings' AND COLUMN_NAME = 'status'
    ) THEN
        ALTER TABLE course_offerings ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'OPEN' AFTER section;
    END IF;

    -- Add course_offerings.created_at
    IF NOT EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS
        WHERE TABLE_SCHEMA = v_schema AND TABLE_NAME = 'course_offerings' AND COLUMN_NAME = 'created_at'
    ) THEN
        ALTER TABLE course_offerings ADD COLUMN created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP AFTER status;
    END IF;

    -- Add ix_offerings_status index
    IF NOT EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.STATISTICS
        WHERE TABLE_SCHEMA = v_schema AND TABLE_NAME = 'course_offerings' AND INDEX_NAME = 'ix_offerings_status'
    ) THEN
        ALTER TABLE course_offerings ADD KEY ix_offerings_status (status);
    END IF;

    -- Add ck_offering_status constraint
    IF NOT EXISTS (
        SELECT 1 FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS
        WHERE TABLE_SCHEMA = v_schema AND TABLE_NAME = 'course_offerings' AND CONSTRAINT_NAME = 'ck_offering_status'
    ) THEN
        ALTER TABLE course_offerings ADD CONSTRAINT ck_offering_status CHECK (status IN ('OPEN', 'CLOSED'));
    END IF;
END //
DELIMITER ;

CALL eduvault_migrate_006();
DROP PROCEDURE IF EXISTS eduvault_migrate_006;
