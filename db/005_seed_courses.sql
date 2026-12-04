-- Placeholder courses (from the Flask seed), one term and its offerings. Safe to re-run.

INSERT IGNORE INTO courses (department_id, code, title, credit_hours)
SELECT id, 'SE101', 'Introduction to Software Engineering', 3 FROM departments WHERE code = 'SE';
INSERT IGNORE INTO program_courses (program_id, course_id, year_level, semester_number)
SELECT p.id, c.id, 1, 1 FROM programs p, courses c WHERE p.code = 'BSc-SE' AND c.code = 'SE101';
INSERT IGNORE INTO courses (department_id, code, title, credit_hours)
SELECT id, 'SE102', 'Fundamentals of Programming I', 4 FROM departments WHERE code = 'SE';
INSERT IGNORE INTO program_courses (program_id, course_id, year_level, semester_number)
SELECT p.id, c.id, 1, 1 FROM programs p, courses c WHERE p.code = 'BSc-SE' AND c.code = 'SE102';
INSERT IGNORE INTO courses (department_id, code, title, credit_hours)
SELECT id, 'SE103', 'Discrete Mathematics for Computing', 3 FROM departments WHERE code = 'SE';
INSERT IGNORE INTO program_courses (program_id, course_id, year_level, semester_number)
SELECT p.id, c.id, 1, 1 FROM programs p, courses c WHERE p.code = 'BSc-SE' AND c.code = 'SE103';
INSERT IGNORE INTO courses (department_id, code, title, credit_hours)
SELECT id, 'SE104', 'Fundamentals of Programming II', 4 FROM departments WHERE code = 'SE';
INSERT IGNORE INTO program_courses (program_id, course_id, year_level, semester_number)
SELECT p.id, c.id, 1, 2 FROM programs p, courses c WHERE p.code = 'BSc-SE' AND c.code = 'SE104';
INSERT IGNORE INTO courses (department_id, code, title, credit_hours)
SELECT id, 'SE105', 'Digital Logic and Computer Architecture', 3 FROM departments WHERE code = 'SE';
INSERT IGNORE INTO program_courses (program_id, course_id, year_level, semester_number)
SELECT p.id, c.id, 1, 2 FROM programs p, courses c WHERE p.code = 'BSc-SE' AND c.code = 'SE105';
INSERT IGNORE INTO courses (department_id, code, title, credit_hours)
SELECT id, 'SE201', 'Data Structures and Algorithms', 4 FROM departments WHERE code = 'SE';
INSERT IGNORE INTO program_courses (program_id, course_id, year_level, semester_number)
SELECT p.id, c.id, 2, 1 FROM programs p, courses c WHERE p.code = 'BSc-SE' AND c.code = 'SE201';
INSERT IGNORE INTO courses (department_id, code, title, credit_hours)
SELECT id, 'SE202', 'Software Requirements Engineering', 3 FROM departments WHERE code = 'SE';
INSERT IGNORE INTO program_courses (program_id, course_id, year_level, semester_number)
SELECT p.id, c.id, 2, 1 FROM programs p, courses c WHERE p.code = 'BSc-SE' AND c.code = 'SE202';
INSERT IGNORE INTO courses (department_id, code, title, credit_hours)
SELECT id, 'SE203', 'Object-Oriented Analysis and Design', 3 FROM departments WHERE code = 'SE';
INSERT IGNORE INTO program_courses (program_id, course_id, year_level, semester_number)
SELECT p.id, c.id, 2, 1 FROM programs p, courses c WHERE p.code = 'BSc-SE' AND c.code = 'SE203';
INSERT IGNORE INTO courses (department_id, code, title, credit_hours)
SELECT id, 'SE204', 'Database Management Systems', 3 FROM departments WHERE code = 'SE';
INSERT IGNORE INTO program_courses (program_id, course_id, year_level, semester_number)
SELECT p.id, c.id, 2, 2 FROM programs p, courses c WHERE p.code = 'BSc-SE' AND c.code = 'SE204';
INSERT IGNORE INTO courses (department_id, code, title, credit_hours)
SELECT id, 'SE205', 'Web Technologies and Applications', 3 FROM departments WHERE code = 'SE';
INSERT IGNORE INTO program_courses (program_id, course_id, year_level, semester_number)
SELECT p.id, c.id, 2, 2 FROM programs p, courses c WHERE p.code = 'BSc-SE' AND c.code = 'SE205';

INSERT IGNORE INTO academic_terms (academic_year, semester_number, is_current)
VALUES ('2026/2027', 1, TRUE);

INSERT IGNORE INTO course_offerings (course_id, term_id, section)
SELECT c.id, t.id, 'A'
FROM courses c
JOIN program_courses pc ON pc.course_id = c.id AND pc.semester_number = 1
JOIN academic_terms t ON t.academic_year = '2026/2027' AND t.semester_number = 1;
