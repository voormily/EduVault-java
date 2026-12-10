package com.eduvault.integration.db;

import com.eduvault.dao.MaterialDao;
import com.eduvault.dao.MaterialReportDao;
import com.eduvault.dao.ReviewDelegationDao;
import com.eduvault.dao.RoleDao;
import com.eduvault.dao.UserDao;
import com.eduvault.model.Program;
import com.eduvault.model.Role;
import com.eduvault.model.User;
import com.eduvault.testutil.TestDatabase;
import com.eduvault.testutil.TestFixtures;
import com.eduvault.util.Passwords;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UserAndMaterialDaoIT {

    @BeforeEach
    void setup() throws Exception {
        TestDatabase.reset();
    }

    @Test
    void userDaoAndRoleDaoCrudAndVerificationWorkEndToEnd() throws Exception {
        try (Connection c = TestDatabase.openVerifiedConnection()) {
            TestFixtures.AcademicSeed seed = TestFixtures.seedStandardUniverse(c);
            UserDao userDao = new UserDao();
            RoleDao roleDao = new RoleDao();

            Program prog = new Program(seed.seProgramId(), "BSc SE", seed.seDeptId(), seed.collegeId());
            int newId = userDao.insertStudent(c, "  Fresh.Student@EDU.LOCAL ", "Fresh Student",
                    Passwords.hash("Pass1234!"), prog, 2025);
            User loaded = userDao.findByEmail(c, "fresh.student@edu.local").orElseThrow();
            assertEquals(newId, loaded.id());
            assertFalse(loaded.emailVerified());

            userDao.markEmailVerified(c, newId);
            assertTrue(userDao.findById(c, newId).orElseThrow().emailVerified());

            userDao.updateFullName(c, newId, "Renamed Student");
            assertEquals("Renamed Student", userDao.findById(c, newId).orElseThrow().fullName());

            String newHash = Passwords.hash("BrandNewPass!99");
            userDao.updatePasswordHash(c, newId, newHash);
            assertTrue(Passwords.matches("BrandNewPass!99", userDao.findById(c, newId).orElseThrow().passwordHash()));

            assertEquals(1, roleDao.activeFor(c, newId).size());
            assertEquals(1, roleDao.lockSystemAdmins(c));

            roleDao.grant(c, newId, Role.INSTRUCTOR, seed.se301OfferingId(), seed.seDeanId());
            assertEquals(2, roleDao.activeFor(c, newId).size());
        }
    }

    @Test
    void materialDaoImportSearchReviewAndDelegationReportDaosWork() throws Exception {
        try (Connection c = TestDatabase.openVerifiedConnection()) {
            TestFixtures.AcademicSeed seed = TestFixtures.seedStandardUniverse(c);
            MaterialDao matDao = new MaterialDao();
            MaterialReportDao reportDao = new MaterialReportDao();
            ReviewDelegationDao delDao = new ReviewDelegationDao();

            // Idempotent importOfficial
            int imp1 = matDao.importOfficial(c, seed.se301Id(), "Official Syllabus", "Desc", "https://drive.google.com/a", seed.seDeanId());
            int imp2 = matDao.importOfficial(c, seed.se301Id(), "Official Syllabus", "Desc", "https://drive.google.com/a", seed.seDeanId());
            assertEquals(imp1, imp2);

            int pendingId = matDao.insert(c, seed.se301Id(), "THIRD_PARTY_NOTES", "Student Summary",
                    "Notes for week 1", "abc.pdf", "week1.pdf", "application/pdf", 500L,
                    "a".repeat(64), null, null, null, null, seed.studentId());

            assertEquals(pendingId, matDao.findDuplicateBySha256(c, seed.se301Id(), "a".repeat(64)).orElseThrow());
            assertTrue(matDao.findDuplicateBySha256(c, seed.se301Id(), "a".repeat(64)).isPresent());

            // Pending hidden from approved search, visible to submitter and scoped reviewers
            assertEquals(1, matDao.searchApproved(c, "Syllabus").size());
            assertEquals(0, matDao.searchApproved(c, "' OR 1=1 --").size());
            assertEquals(1, matDao.listBySubmitter(c, seed.studentId(), 5).size());
            assertEquals(2, matDao.listAllForScope(c, false, Set.of(), Set.of(seed.seDeptId()), Set.of()).size());

            // Approve pending item
            assertEquals(1, matDao.updateReviewDecision(c, pendingId, "APPROVED", false, seed.seDeanId(), "Good notes"));
            assertEquals(2, matDao.listApprovedByCourse(c, seed.se301Id()).size());
            assertEquals(2, matDao.listNewestApproved(c, 5).size());

            // Report & Resolve
            int repId = reportDao.insert(c, pendingId, seed.studentId(), "Broken diagram page 2");
            List<Map<String, Object>> open = reportDao.listOpenForScope(c, false, Set.of(), Set.of(seed.seDeptId()));
            assertEquals(1, open.size());
            assertTrue(reportDao.listOpenForScope(c, false, Set.of(), Set.of(seed.otherDeptId())).isEmpty());
            assertEquals(1, reportDao.resolve(c, repId, seed.seDeanId()));
            assertTrue(reportDao.listOpenForScope(c, true, Set.of(), Set.of()).isEmpty());

            // Delegation
            assertTrue(delDao.holdsInstructorOnCourse(c, seed.se301Id(), seed.instructorId()));
            assertFalse(delDao.holdsInstructorOnCourse(c, seed.se101Id(), seed.instructorId()));
            int delId = delDao.grant(c, seed.se301Id(), seed.instructorId(), seed.seDeanId());
            assertTrue(delDao.isDelegatedForCourse(c, seed.se301Id(), seed.instructorId()));
            assertEquals(Set.of(seed.se301Id()), delDao.delegatedCourseIds(c, seed.instructorId()));
            delDao.revoke(c, delId);
            assertFalse(delDao.isDelegatedForCourse(c, seed.se301Id(), seed.instructorId()));
        }
    }
}
