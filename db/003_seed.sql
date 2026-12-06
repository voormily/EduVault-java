-- Starter data so students can pick a program. Safe to run more than once.
INSERT IGNORE INTO colleges (name, code) VALUES ('College of Technology & Computing', 'COT');

INSERT IGNORE INTO departments (college_id, name, code)
SELECT id, 'Software Engineering', 'SE' FROM colleges WHERE code = 'COT';

INSERT IGNORE INTO programs (department_id, name, code, degree_level, duration_years)
SELECT d.id, 'BSc Software Engineering', 'BSc-SE', 'BSc', 5
FROM departments d JOIN colleges c ON c.id = d.college_id
WHERE d.code = 'SE' AND c.code = 'COT';
 