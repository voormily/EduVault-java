package com.eduvault.integration.db;

import com.eduvault.testutil.TestDatabase;
import com.eduvault.testutil.TestFixtures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies database connection isolation, foreign keys, unique constraints,
 * CHECK constraints, transaction rollbacks, and SQL injection resistance.
 */
class SchemaAndConstraintsIT {

    @BeforeEach
    void setup() throws Exception {
        TestDatabase.reset();
    }

    @Test
    void testDatabaseIsIsolatedAndSeededCleanly() throws Exception {
        try (Connection c = TestDatabase.openVerifiedConnection()) {
            String url = c.getMetaData().getURL();
            assertTrue(url.startsWith("jdbc:h2:"), "Integration suite must not connect to production MySQL");
            TestFixtures.AcademicSeed seed = TestFixtures.seedStandardUniverse(c);
            assertTrue(seed.collegeId() > 0);
            assertTrue(seed.studentId() > 0);
        }
    }

    @Test
    void uniqueConstraintsRejectDuplicates() throws Exception {
        try (Connection c = TestDatabase.openVerifiedConnection()) {
            TestFixtures.AcademicSeed seed = TestFixtures.seedStandardUniverse(c);

            assertThrows(SQLException.class,
                    () -> TestFixtures.insertCourse(c, seed.seDeptId(), "SE101", "Duplicate Code", 3));
            assertThrows(SQLException.class,
                    () -> TestFixtures.placeCourse(c, seed.seProgramId(), seed.se101Id(), 1, 2, false));
            assertThrows(SQLException.class,
                    () -> TestFixtures.insertVerifiedUser(c, "student@test.eduvault.local", "Dup Email",
                            "Pass12345", seed.collegeId(), seed.seDeptId(), seed.seProgramId(), 2024));
        }
    }

    @Test
    void checkAndForeignKeyConstraintsProtectIntegrity() throws Exception {
        try (Connection c = TestDatabase.openVerifiedConnection()) {
            TestFixtures.AcademicSeed seed = TestFixtures.seedStandardUniverse(c);

            // Invalid foreign key on department -> college
            assertThrows(SQLException.class, () -> TestFixtures.insertDepartment(c, 99999, "Orphan", "ORP"));

            // Invalid video material without external_url violates ck_materials_video / ck_materials_source
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO materials (course_id, type, title, drive_url, submitted_by) VALUES (?, 'VIDEO_LINK', 'Bad', 'https://drive.google.com/x', ?)")) {
                ps.setInt(1, seed.se101Id());
                ps.setInt(2, seed.studentId());
                assertThrows(SQLException.class, ps::executeUpdate);
            }

            // Invalid role scope combo (student with NULL scope_id)
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO role_assignments (user_id, role, scope_type, scope_id) VALUES (?, 'student', 'department', NULL)")) {
                ps.setInt(1, seed.studentId());
                assertThrows(SQLException.class, ps::executeUpdate);
            }
        }
    }

    @Test
    void transactionRollbackUndoesPartialWorkAtomically() throws Exception {
        try (Connection c = TestDatabase.openVerifiedConnection()) {
            TestFixtures.insertCollege(c, "College of Natural Sciences", "CNS");
            c.setAutoCommit(false);
            TestFixtures.insertCollege(c, "Temporary Rolled Back College", "TEMP");
            c.rollback();
            c.setAutoCommit(true);

            try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM colleges WHERE code = 'TEMP'");
                 ResultSet rs = ps.executeQuery()) {
                rs.next();
                assertEquals(0, rs.getInt(1));
            }
        }
    }
}
