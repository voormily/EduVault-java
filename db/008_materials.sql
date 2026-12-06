-- Idempotent migration for Step 5b: materials, material_reports, and review_delegations.
-- Safe to run multiple times on MySQL 8+.

CREATE TABLE IF NOT EXISTS materials (
    id INT AUTO_INCREMENT PRIMARY KEY,
    course_id INT NOT NULL,
    type VARCHAR(30) NOT NULL,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    is_official BOOLEAN NOT NULL DEFAULT FALSE,
    stored_path VARCHAR(500),
    original_filename VARCHAR(255),
    mime_type VARCHAR(150),
    size_bytes BIGINT,
    sha256 CHAR(64),
    drive_url VARCHAR(1000),
    external_url VARCHAR(1000),
    academic_year VARCHAR(20),
    exam_semester INT,
    submitted_by INT NOT NULL,
    submitted_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_by INT,
    reviewed_at DATETIME,
    review_note TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uq_materials_course_sha256 (course_id, sha256),
    KEY ix_materials_course_type_status (course_id, type, status),
    KEY ix_materials_submitted_by (submitted_by),
    KEY ix_materials_status (status),
    CONSTRAINT ck_materials_type CHECK (type IN (
        'OFFICIAL_MODULE', 'THIRD_PARTY_NOTES', 'PAST_MID_EXAM', 'PAST_FINAL_EXAM', 'VIDEO_LINK'
    )),
    CONSTRAINT ck_materials_status CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'DEPRECATED')),
    CONSTRAINT ck_materials_semester CHECK (exam_semester IS NULL OR exam_semester IN (1, 2)),
    CONSTRAINT ck_materials_source CHECK (stored_path IS NOT NULL OR drive_url IS NOT NULL OR external_url IS NOT NULL),
    CONSTRAINT ck_materials_video CHECK (
        type <> 'VIDEO_LINK' OR (external_url IS NOT NULL AND stored_path IS NULL AND drive_url IS NULL)
    ),
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    FOREIGN KEY (submitted_by) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (reviewed_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS material_reports (
    id INT AUTO_INCREMENT PRIMARY KEY,
    material_id INT NOT NULL,
    reported_by INT NOT NULL,
    reason TEXT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolved BOOLEAN NOT NULL DEFAULT FALSE,
    resolved_by INT,
    resolved_at DATETIME,
    KEY ix_mat_reports_open (resolved, created_at),
    KEY ix_mat_reports_material (material_id),
    FOREIGN KEY (material_id) REFERENCES materials(id) ON DELETE CASCADE,
    FOREIGN KEY (reported_by) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (resolved_by) REFERENCES users(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS review_delegations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    course_id INT NOT NULL,
    user_id INT NOT NULL,
    delegated_by INT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_review_delegation (course_id, user_id),
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (delegated_by) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;
