-- Isolated H2 test schema (MODE=MySQL), mirroring db/schema.sql + migrations 002, 010.

CREATE TABLE IF NOT EXISTS colleges (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL UNIQUE,
    code VARCHAR(20) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS departments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    college_id INT NOT NULL,
    name VARCHAR(150) NOT NULL,
    code VARCHAR(20) NOT NULL,
    CONSTRAINT uq_departments_college_code UNIQUE (college_id, code),
    FOREIGN KEY (college_id) REFERENCES colleges(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS programs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    department_id INT NOT NULL,
    name VARCHAR(150) NOT NULL,
    code VARCHAR(20) NOT NULL,
    degree_level VARCHAR(50) NOT NULL DEFAULT 'BSc',
    duration_years INT NOT NULL DEFAULT 4,
    CONSTRAINT uq_programs_dept_code UNIQUE (department_id, code),
    FOREIGN KEY (department_id) REFERENCES departments(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS courses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    department_id INT NOT NULL,
    code VARCHAR(20) NOT NULL UNIQUE,
    title VARCHAR(200) NOT NULL,
    credit_hours INT NULL DEFAULT NULL,
    description TEXT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (department_id) REFERENCES departments(id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS ix_courses_active ON courses(active);

CREATE TABLE IF NOT EXISTS program_courses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    program_id INT NOT NULL,
    course_id INT NOT NULL,
    year_level INT NOT NULL,
    semester_number INT NOT NULL,
    is_required BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_program_courses UNIQUE (program_id, course_id),
    CONSTRAINT ck_pc_semester CHECK (semester_number IN (1, 2)),
    CONSTRAINT ck_pc_year CHECK (year_level BETWEEN 1 AND 7),
    FOREIGN KEY (program_id) REFERENCES programs(id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS ix_pc_program_year_sem ON program_courses(program_id, year_level, semester_number);

CREATE TABLE IF NOT EXISTS academic_terms (
    id INT AUTO_INCREMENT PRIMARY KEY,
    academic_year VARCHAR(20) NOT NULL,
    semester_number INT NOT NULL,
    start_date DATE,
    end_date DATE,
    is_current BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT uq_terms_year_sem UNIQUE (academic_year, semester_number),
    CONSTRAINT ck_terms_semester CHECK (semester_number IN (1, 2))
);

CREATE TABLE IF NOT EXISTS course_offerings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    course_id INT NOT NULL,
    term_id INT NOT NULL,
    section VARCHAR(10) NOT NULL DEFAULT 'A',
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_offerings UNIQUE (course_id, term_id, section),
    CONSTRAINT ck_offering_status CHECK (status IN ('OPEN', 'CLOSED')),
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    FOREIGN KEY (term_id) REFERENCES academic_terms(id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS ix_offerings_status ON course_offerings(status);

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    password_hash VARCHAR(255),
    google_sub VARCHAR(255) UNIQUE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    email_verified_at TIMESTAMP NULL,
    last_login_at TIMESTAMP,
    last_role VARCHAR(30) NULL DEFAULT NULL,
    college_id INT,
    department_id INT,
    program_id INT,
    entry_year INT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (college_id) REFERENCES colleges(id) ON DELETE SET NULL,
    FOREIGN KEY (department_id) REFERENCES departments(id) ON DELETE SET NULL,
    FOREIGN KEY (program_id) REFERENCES programs(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS role_assignments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    role VARCHAR(30) NOT NULL,
    scope_type VARCHAR(20) NOT NULL,
    scope_id INT,
    granted_by_id INT,
    revoked_at TIMESTAMP,
    revoked_by_id INT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    scope_key INT GENERATED ALWAYS AS (COALESCE(scope_id, 0)),
    active_marker TINYINT GENERATED ALWAYS AS (CASE WHEN revoked_at IS NULL THEN 1 ELSE NULL END),
    CONSTRAINT uq_role_active UNIQUE (user_id, role, scope_type, scope_key, active_marker),
    CONSTRAINT ck_role_scope CHECK (
        (role = 'system_admin' AND scope_type = 'platform' AND scope_id IS NULL) OR
        (role = 'college_admin' AND scope_type = 'college' AND scope_id IS NOT NULL) OR
        (role = 'department_dean' AND scope_type = 'department' AND scope_id IS NOT NULL) OR
        (role = 'instructor' AND scope_type = 'offering' AND scope_id IS NOT NULL) OR
        (role = 'student' AND scope_type = 'department' AND scope_id IS NOT NULL)
    ),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (granted_by_id) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (revoked_by_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS email_tokens (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    token_hash CHAR(64) NOT NULL UNIQUE,
    expires_at TIMESTAMP NOT NULL,
    used_at TIMESTAMP NULL,
    created_at TIMESTAMP NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS password_resets (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    token_hash CHAR(64) NOT NULL UNIQUE,
    expires_at TIMESTAMP NOT NULL,
    used_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS ix_password_resets_user_created ON password_resets(user_id, created_at);

CREATE TABLE IF NOT EXISTS activity_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT,
    action VARCHAR(100) NOT NULL,
    target_type VARCHAR(50),
    target_id INT,
    details TEXT,
    ip_address VARCHAR(45),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);
CREATE INDEX IF NOT EXISTS ix_logs_action ON activity_logs(action);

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
    submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_by INT,
    reviewed_at TIMESTAMP,
    review_note TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_materials_course_sha256 UNIQUE (course_id, sha256),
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
);
CREATE INDEX IF NOT EXISTS ix_materials_course_type_status ON materials(course_id, type, status);
CREATE INDEX IF NOT EXISTS ix_materials_submitted_by ON materials(submitted_by);
CREATE INDEX IF NOT EXISTS ix_materials_status ON materials(status);

CREATE TABLE IF NOT EXISTS material_reports (
    id INT AUTO_INCREMENT PRIMARY KEY,
    material_id INT NOT NULL,
    reported_by INT NOT NULL,
    reason TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolved BOOLEAN NOT NULL DEFAULT FALSE,
    resolved_by INT,
    resolved_at TIMESTAMP,
    FOREIGN KEY (material_id) REFERENCES materials(id) ON DELETE CASCADE,
    FOREIGN KEY (reported_by) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (resolved_by) REFERENCES users(id) ON DELETE SET NULL
);
CREATE INDEX IF NOT EXISTS ix_mat_reports_open ON material_reports(resolved, created_at);
CREATE INDEX IF NOT EXISTS ix_mat_reports_material ON material_reports(material_id);

CREATE TABLE IF NOT EXISTS review_delegations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    course_id INT NOT NULL,
    user_id INT NOT NULL,
    delegated_by INT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_review_delegation UNIQUE (course_id, user_id),
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (delegated_by) REFERENCES users(id) ON DELETE CASCADE
);

-- MySQL helper aliases for H2 test compatibility (zero change to production SQL!)
CREATE ALIAS IF NOT EXISTS FIELD FOR "com.eduvault.testutil.TestDatabase.mysqlField";
CREATE ALIAS IF NOT EXISTS UTC_TIMESTAMP FOR "com.eduvault.testutil.TestDatabase.utcTimestamp";
