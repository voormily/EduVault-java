-- Step 4: course offerings. Run once.
CREATE TABLE course_offerings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    course_id INT NOT NULL,
    term_id INT NOT NULL,
    section VARCHAR(20) NOT NULL DEFAULT 'A',
    UNIQUE KEY uq_offerings (course_id, term_id, section),
    FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    FOREIGN KEY (term_id) REFERENCES academic_terms(id) ON DELETE CASCADE
) ENGINE=InnoDB;
