package com.eduvault.integration.db;

import com.eduvault.dao.CatalogDao;
import com.eduvault.dao.CourseDao;
import com.eduvault.dao.CourseOfferingDao;
import com.eduvault.dao.ProgramCourseDao;
import com.eduvault.dao.ProgramDao;
import com.eduvault.dao.StructureDao;
import com.eduvault.testutil.TestDatabase;
import com.eduvault.testutil.TestFixtures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class StructureAndCatalogDaoIT {

    @BeforeEach
    void setup() throws Exception {
        TestDatabase.reset();
    }

    @Test
    void structureAndProgramDaosReadInsertedHierarchy() throws Exception {
        try (Connection c = TestDatabase.openVerifiedConnection()) {
            TestFixtures.AcademicSeed seed = TestFixtures.seedStandardUniverse(c);
            StructureDao structure = new StructureDao();
            ProgramDao programs = new ProgramDao();

            assertEquals(1, structure.colleges(c).size());
            assertEquals(2, structure.departments(c).size());
            assertEquals(seed.collegeId(), structure.collegeOf(c, seed.seDeptId()));
            assertEquals(0, structure.collegeOf(c, 9999));
            assertTrue(structure.collegeExists(c, seed.collegeId()));
            assertFalse(structure.collegeExists(c, 9999));
            assertEquals(1, programs.findAll(c).size());
        }
    }

    @Test
    void courseDaoNormalizesCodesSearchesSafelyAndTogglesActiveFlag() throws Exception {
        try (Connection c = TestDatabase.openVerifiedConnection()) {
            TestFixtures.AcademicSeed seed = TestFixtures.seedStandardUniverse(c);
            CourseDao dao = new CourseDao();

            int id = dao.insert(c, seed.seDeptId(), "  seng3099 ", "Cloud Computing", 3, "Distributed systems", true);
            assertTrue(dao.codeExists(c, "seng3099"));
            assertEquals("SENG3099", dao.findById(c, id).orElseThrow().get("code"));
            assertEquals("Cloud Computing", dao.findByCode(c, "seng3099").orElseThrow().get("title"));
            assertEquals(seed.seDeptId(), dao.departmentOf(c, id).orElseThrow());

            // SQL injection attempt must be treated as literal search string and return 0 rows
            assertTrue(dao.search(c, "' OR '1'='1").isEmpty());
            assertEquals(1, dao.search(c, "Cloud").size());

            dao.setActive(c, id, false);
            assertEquals(false, dao.findById(c, id).orElseThrow().get("active"));

            assertThrows(IllegalArgumentException.class, () -> dao.insert(c, seed.seDeptId(), "", "Valid", 3, null, true));
            assertThrows(IllegalArgumentException.class, () -> dao.insert(c, seed.seDeptId(), "BAD2", "", 3, null, true));
        }
    }

    @Test
    void programCourseDaoAllowsSharedCourseAcrossProgramsAndValidatesBounds() throws Exception {
        try (Connection c = TestDatabase.openVerifiedConnection()) {
            TestFixtures.AcademicSeed seed = TestFixtures.seedStandardUniverse(c);
            ProgramCourseDao pcDao = new ProgramCourseDao();

            int csProgId = TestFixtures.insertProgram(c, seed.otherDeptId(), "BSc Computer Science", "BSc-CS", "BSc", 4);
            // Place existing SE101 (already in BSc-SE Y1S1) into BSc-CS at Y2S2
            pcDao.insert(c, csProgId, seed.se101Id(), 2, 2, true);

            Map<Integer, Map<Integer, List<Map<String, Object>>>> groupedSe = pcDao.listByProgramGrouped(c, seed.seProgramId());
            assertTrue(groupedSe.containsKey(1));
            assertTrue(groupedSe.containsKey(3));

            Map<Integer, Map<Integer, List<Map<String, Object>>>> groupedCs = pcDao.listByProgramGrouped(c, csProgId);
            assertEquals("SE101", groupedCs.get(2).get(2).get(0).get("courseCode"));

            // Exceeds 4-year duration of BSc-CS
            assertThrows(IllegalArgumentException.class,
                    () -> pcDao.insert(c, csProgId, seed.se301Id(), 5, 1, false));
            // Invalid semester 3
            assertThrows(IllegalArgumentException.class,
                    () -> pcDao.insert(c, csProgId, seed.se301Id(), 1, 3, false));
        }
    }

    @Test
    void offeringAndCatalogDaosQueryActiveTermsAndInstructors() throws Exception {
        try (Connection c = TestDatabase.openVerifiedConnection()) {
            TestFixtures.AcademicSeed seed = TestFixtures.seedStandardUniverse(c);
            CourseOfferingDao offDao = new CourseOfferingDao();
            CatalogDao catalogDao = new CatalogDao();

            assertEquals(1, offDao.findByCourse(c, seed.se301Id()).size());
            assertEquals(1, offDao.findActiveByTerm(c, "2026/2027", 1).size());

            offDao.updateStatus(c, seed.se301OfferingId(), "CLOSED");
            assertEquals(0, offDao.findActiveByTerm(c, "2026/2027", 1).size());

            assertEquals(1, offDao.instructorsByOffering(c).get(seed.se301OfferingId()).size());
            assertEquals(1, catalogDao.terms(c).size());
            assertEquals(2, catalogDao.placements(c).size());
        }
    }
}
