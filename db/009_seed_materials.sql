-- Separate idempotent placeholder seed script for Step 5b (SE materials).
-- Uses placeholder external_url / drive_url values only (no real uploaded files).
-- Safe to run multiple times without duplicating rows or modifying existing data.

SET @seed_user_id = (
    SELECT u.id FROM users u
    JOIN role_assignments ra ON ra.user_id = u.id
    WHERE ra.role = 'system_admin' AND ra.revoked_at IS NULL
    ORDER BY u.id LIMIT 1
);
SET @seed_user_id = COALESCE(@seed_user_id, (SELECT id FROM users ORDER BY id LIMIT 1));

SET @c_seng3041 = (SELECT id FROM courses WHERE code = 'SENG3041' LIMIT 1);
SET @c_seng3042 = (SELECT id FROM courses WHERE code = 'SENG3042' LIMIT 1);
SET @c_se101    = (SELECT id FROM courses WHERE code = 'SE101' LIMIT 1);
SET @c_se201    = (SELECT id FROM courses WHERE code = 'SE201' LIMIT 1);

-- 1. OFFICIAL_MODULE (APPROVED + is_official=TRUE)
INSERT INTO materials (course_id, type, title, description, status, is_official, drive_url, submitted_by, reviewed_by, reviewed_at)
SELECT @c_seng3041, 'OFFICIAL_MODULE', '[Placeholder] Software Design Official Module Ch.1-4',
       'Placeholder Drive-linked official module for architectural patterns.',
       'APPROVED', TRUE, 'https://drive.google.com/drive/folders/placeholder-seng3041-official',
       @seed_user_id, @seed_user_id, UTC_TIMESTAMP()
WHERE @c_seng3041 IS NOT NULL AND @seed_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM materials WHERE course_id = @c_seng3041 AND title = '[Placeholder] Software Design Official Module Ch.1-4'
  );

-- 2. THIRD_PARTY_NOTES (APPROVED, unofficial)
INSERT INTO materials (course_id, type, title, description, status, is_official, external_url, submitted_by, reviewed_by, reviewed_at)
SELECT @c_se101, 'THIRD_PARTY_NOTES', '[Placeholder] SE101 Student Summary Notes',
       'Placeholder community summary notes (unofficial).',
       'APPROVED', FALSE, 'https://example.edu/placeholders/se101-notes.pdf',
       @seed_user_id, @seed_user_id, UTC_TIMESTAMP()
WHERE @c_se101 IS NOT NULL AND @seed_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM materials WHERE course_id = @c_se101 AND title = '[Placeholder] SE101 Student Summary Notes'
  );

-- 3. PAST_MID_EXAM (APPROVED)
INSERT INTO materials (course_id, type, title, description, status, is_official, drive_url, academic_year, exam_semester, submitted_by, reviewed_by, reviewed_at)
SELECT @c_se201, 'PAST_MID_EXAM', '[Placeholder] DSA Midterm Exam Paper',
       'Placeholder past midterm paper for practice.',
       'APPROVED', FALSE, 'https://drive.google.com/file/d/placeholder-se201-mid/view',
       '2025/2026', 1, @seed_user_id, @seed_user_id, UTC_TIMESTAMP()
WHERE @c_se201 IS NOT NULL AND @seed_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM materials WHERE course_id = @c_se201 AND title = '[Placeholder] DSA Midterm Exam Paper'
  );

-- 4. PAST_FINAL_EXAM (DEPRECATED)
INSERT INTO materials (course_id, type, title, description, status, is_official, external_url, academic_year, exam_semester, submitted_by, reviewed_by, reviewed_at, review_note)
SELECT @c_se201, 'PAST_FINAL_EXAM', '[Placeholder] Old Curriculum DSA Final Exam',
       'Superseded past final exam retained for reference.',
       'DEPRECATED', FALSE, 'https://example.edu/placeholders/se201-old-final.pdf',
       '2023/2024', 2, @seed_user_id, @seed_user_id, UTC_TIMESTAMP(), 'Replaced by revised 2025 syllabus.'
WHERE @c_se201 IS NOT NULL AND @seed_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM materials WHERE course_id = @c_se201 AND title = '[Placeholder] Old Curriculum DSA Final Exam'
  );

-- 5. VIDEO_LINK (PENDING)
INSERT INTO materials (course_id, type, title, description, status, is_official, external_url, submitted_by)
SELECT @c_seng3042, 'VIDEO_LINK', '[Placeholder] Servlet & JDBC Architecture Lecture Video',
       'Placeholder video lecture awaiting reviewer approval.',
       'PENDING', FALSE, 'https://example.edu/videos/seng3042-servlets',
       @seed_user_id
WHERE @c_seng3042 IS NOT NULL AND @seed_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM materials WHERE course_id = @c_seng3042 AND title = '[Placeholder] Servlet & JDBC Architecture Lecture Video'
  );

-- 6. THIRD_PARTY_NOTES (REJECTED)
INSERT INTO materials (course_id, type, title, description, status, is_official, external_url, submitted_by, reviewed_by, reviewed_at, review_note)
SELECT @c_seng3041, 'THIRD_PARTY_NOTES', '[Placeholder] Incomplete Architecture Slides',
       'Placeholder rejected submission example.',
       'REJECTED', FALSE, 'https://example.edu/placeholders/incomplete-slides',
       @seed_user_id, @seed_user_id, UTC_TIMESTAMP(), 'Missing chapters 2 and 3; please resubmit complete deck.'
WHERE @c_seng3041 IS NOT NULL AND @seed_user_id IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM materials WHERE course_id = @c_seng3041 AND title = '[Placeholder] Incomplete Architecture Slides'
  );
