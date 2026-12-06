-- Separate placeholder seed script for Software Engineering (COT > SE > BSc-SE).
-- NOTE: All codes and titles below are PLACEHOLDER curriculum items; real curriculum data will replace/extend them later.
-- Idempotent and non-destructive: uses INSERT IGNORE and never touches existing data or other departments (e.g., cs/it).

SET @se_dept_id = (
    SELECT d.id
    FROM departments d
    JOIN colleges c ON c.id = d.college_id
    WHERE c.code = 'COT' AND d.code = 'SE'
    LIMIT 1
);

SET @bsc_se_id = (
    SELECT p.id
    FROM programs p
    WHERE p.department_id = @se_dept_id AND p.code = 'BSc-SE'
    LIMIT 1
);

-- Placeholder SE courses across Years 3 to 5
INSERT IGNORE INTO courses (department_id, code, title, credit_hours, description, active)
SELECT @se_dept_id, 'SENG3041', '[Placeholder] Software Design & Architecture', 4,
       'Placeholder curriculum course: architectural patterns, modularity, and UML.', TRUE
WHERE @se_dept_id IS NOT NULL;

INSERT IGNORE INTO courses (department_id, code, title, credit_hours, description, active)
SELECT @se_dept_id, 'SENG3042', '[Placeholder] Web Engineering & Enterprise Systems', 4,
       'Placeholder curriculum course: server-side Java, HTTP, and data persistence.', TRUE
WHERE @se_dept_id IS NOT NULL;

INSERT IGNORE INTO courses (department_id, code, title, credit_hours, description, active)
SELECT @se_dept_id, 'SENG4041', '[Placeholder] Software Testing & Quality Assurance', 3,
       'Placeholder curriculum course: verification, test automation, and CI practices.', TRUE
WHERE @se_dept_id IS NOT NULL;

INSERT IGNORE INTO courses (department_id, code, title, credit_hours, description, active)
SELECT @se_dept_id, 'SENG4042', '[Placeholder Elective] Distributed & Cloud Systems', 3,
       'Placeholder elective course: consensus, scalability, and cloud deployment.', TRUE
WHERE @se_dept_id IS NOT NULL;

INSERT IGNORE INTO courses (department_id, code, title, credit_hours, description, active)
SELECT @se_dept_id, 'SENG5041', '[Placeholder] Senior Capstone Project I', NULL,
       'Placeholder capstone course: industry/research project initiation (credit hours TBD).', TRUE
WHERE @se_dept_id IS NOT NULL;

INSERT IGNORE INTO courses (department_id, code, title, credit_hours, description, active)
SELECT @se_dept_id, 'SENG5042', '[Placeholder Elective] Formal Methods & Dependable Systems', 3,
       'Placeholder elective course: specification and safety-critical verification.', TRUE
WHERE @se_dept_id IS NOT NULL;

-- Place placeholder courses into BSc-SE across Years 3-5, Semesters 1-2
INSERT IGNORE INTO program_courses (program_id, course_id, year_level, semester_number, is_required)
SELECT @bsc_se_id, id, 3, 1, TRUE FROM courses WHERE @bsc_se_id IS NOT NULL AND code = 'SENG3041';

INSERT IGNORE INTO program_courses (program_id, course_id, year_level, semester_number, is_required)
SELECT @bsc_se_id, id, 3, 2, TRUE FROM courses WHERE @bsc_se_id IS NOT NULL AND code = 'SENG3042';

INSERT IGNORE INTO program_courses (program_id, course_id, year_level, semester_number, is_required)
SELECT @bsc_se_id, id, 4, 1, TRUE FROM courses WHERE @bsc_se_id IS NOT NULL AND code = 'SENG4041';

INSERT IGNORE INTO program_courses (program_id, course_id, year_level, semester_number, is_required)
SELECT @bsc_se_id, id, 4, 2, FALSE FROM courses WHERE @bsc_se_id IS NOT NULL AND code = 'SENG4042';

INSERT IGNORE INTO program_courses (program_id, course_id, year_level, semester_number, is_required)
SELECT @bsc_se_id, id, 5, 1, TRUE FROM courses WHERE @bsc_se_id IS NOT NULL AND code = 'SENG5041';

INSERT IGNORE INTO program_courses (program_id, course_id, year_level, semester_number, is_required)
SELECT @bsc_se_id, id, 5, 2, FALSE FROM courses WHERE @bsc_se_id IS NOT NULL AND code = 'SENG5042';

-- Ensure a 2026/2027 Semester 1 term exists and create one sample OPEN offering
INSERT IGNORE INTO academic_terms (academic_year, semester_number, is_current)
VALUES ('2026/2027', 1, TRUE);

SET @term_id = (
    SELECT id FROM academic_terms
    WHERE academic_year = '2026/2027' AND semester_number = 1
    LIMIT 1
);

INSERT IGNORE INTO course_offerings (course_id, term_id, section, status)
SELECT id, @term_id, 'A', 'OPEN'
FROM courses
WHERE code = 'SENG3041' AND @term_id IS NOT NULL;
