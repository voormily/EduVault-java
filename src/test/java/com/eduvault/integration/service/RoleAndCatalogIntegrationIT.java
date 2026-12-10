package com.eduvault.integration.service;

import com.eduvault.model.Assignment;
import com.eduvault.service.AuthException;
import com.eduvault.service.CatalogService;
import com.eduvault.service.RoleService;
import com.eduvault.service.StructureService;
import com.eduvault.testutil.TestDatabase;
import com.eduvault.testutil.TestFixtures;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifies server-side RBAC, scope isolation, role promotion, and catalog operations.
 */
class RoleAndCatalogIntegrationIT {

    private final StructureService structureSvc = new StructureService();
    private final RoleService roleSvc = new RoleService();
    private final CatalogService catalogSvc = new CatalogService();

    private TestFixtures.AcademicSeed seed;
    private List<Assignment> sysRoles;
    private List<Assignment> colAdminRoles;
    private List<Assignment> seDeanRoles;
    private List<Assignment> csDeanRoles;
    private List<Assignment> instructorRoles;
    private List<Assignment> studentRoles;

    @BeforeEach
    void setup() throws Exception {
        TestDatabase.reset();
        try (Connection c = TestDatabase.openVerifiedConnection()) {
            seed = TestFixtures.seedStandardUniverse(c);
            sysRoles = TestFixtures.activeRoles(c, seed.systemAdminId());
            colAdminRoles = TestFixtures.activeRoles(c, seed.collegeAdminId());
            seDeanRoles = TestFixtures.activeRoles(c, seed.seDeanId());
            csDeanRoles = TestFixtures.activeRoles(c, seed.otherDeanId());
            instructorRoles = TestFixtures.activeRoles(c, seed.instructorId());
            studentRoles = TestFixtures.activeRoles(c, seed.studentId());
        }
    }

    @Test
    void structureManagementEnforcesSystemAndCollegeAdminBoundaries() throws Exception {
        // Only System Admin can create colleges
        assertThrows(AuthException.class,
                () -> structureSvc.addCollege(seed.collegeAdminId(), colAdminRoles, "College of Science", "COS"));
        structureSvc.addCollege(seed.systemAdminId(), sysRoles, "College of Science", "COS");

        // Duplicate code rejected cleanly
        assertThrows(AuthException.class,
                () -> structureSvc.addCollege(seed.systemAdminId(), sysRoles, "Other", "COS"));

        // College Admin can add department/program in COT, blocked in COS (id 2)
        structureSvc.addDepartment(seed.collegeAdminId(), colAdminRoles,
                String.valueOf(seed.collegeId()), "Information Systems", "IS");
        assertThrows(AuthException.class,
                () -> structureSvc.addDepartment(seed.collegeAdminId(), colAdminRoles, "2", "Physics", "PHY"));

        // Dean cannot add structure
        assertThrows(AuthException.class,
                () -> structureSvc.addDepartment(seed.seDeanId(), seDeanRoles,
                        String.valueOf(seed.collegeId()), "Blocked", "BLK"));
    }

    @Test
    void collegeAdminAndDeanRolePromotionAndLastAdminProtection() throws Exception {
        // College Admin promotes verified student to Instructor on SE301 offering
        roleSvc.grant(seed.collegeAdminId(), "student@test.eduvault.local",
                "instructor:" + seed.se301OfferingId());
        var lookup = roleSvc.lookup(seed.collegeAdminId(), "student@test.eduvault.local");
        assertTrue(lookup.held().stream().anyMatch(a -> a.role().code().equals("instructor")));

        // Dean can also hold Instructor role (College Admin grants instructor on offering to SE Dean)
        catalogSvc.assignInstructor(seed.collegeAdminId(), colAdminRoles,
                String.valueOf(seed.se301OfferingId()), "sedean@test.eduvault.local");
        try (Connection c = TestDatabase.openVerifiedConnection()) {
            List<Assignment> deanNow = TestFixtures.activeRoles(c, seed.seDeanId());
            assertTrue(deanNow.stream().anyMatch(a -> a.role().code().equals("department_dean")));
            assertTrue(deanNow.stream().anyMatch(a -> a.role().code().equals("instructor")));
        }

        // Nobody can revoke the sole system admin
        int sysAssignId = sysRoles.get(0).id();
        assertThrows(AuthException.class,
                () -> roleSvc.revoke(seed.collegeAdminId(), String.valueOf(sysAssignId)));

        // Out-of-department CS Dean cannot grant instructor on SE301 offering
        assertThrows(AuthException.class, () -> roleSvc.grant(
                seed.otherDeanId(), "student@test.eduvault.local", "instructor:" + seed.se301OfferingId()));
    }

    @Test
    void catalogOperationsEnforceDeanDepartmentScopingAndValidations() throws Exception {
        // Only System Admin creates terms
        assertEquals(403, assertThrows(AuthException.class,
                () -> catalogSvc.addTerm(seed.seDeanId(), seDeanRoles, "2027/2028", "1", false)).status());
        catalogSvc.addTerm(seed.systemAdminId(), sysRoles, "2027/2028", "1", true);

        // SE Dean creates course, placement, offering in SE, but receives 403 for CS department
        int courseId = catalogSvc.addCourse(seed.seDeanId(), seDeanRoles,
                String.valueOf(seed.seDeptId()), "seng4012", "Formal Verification", "3", "Model checking");
        assertEquals(403, assertThrows(AuthException.class, () -> catalogSvc.addCourse(
                seed.seDeanId(), seDeanRoles, String.valueOf(seed.otherDeptId()), "CS999", "Hack", "3")).status());

        // Duplicate code rejected
        assertThrows(AuthException.class, () -> catalogSvc.addCourse(
                seed.seDeanId(), seDeanRoles, String.valueOf(seed.seDeptId()), "SENG4012", "Dup", "3"));

        // Placement out-of-range year (program duration is 5) or invalid semester rejected
        assertThrows(AuthException.class, () -> catalogSvc.placeCourse(
                seed.seDeanId(), seDeanRoles, String.valueOf(courseId), String.valueOf(seed.seProgramId()), "6", "1"));
        catalogSvc.placeCourse(seed.seDeanId(), seDeanRoles,
                String.valueOf(courseId), String.valueOf(seed.seProgramId()), "4", "2", true);

        int offeringId = catalogSvc.addOffering(seed.seDeanId(), seDeanRoles,
                String.valueOf(courseId), String.valueOf(seed.termId()), "b", "OPEN");
        catalogSvc.updateOfferingStatus(seed.seDeanId(), seDeanRoles, String.valueOf(offeringId), "CLOSED");

        // Student and CS Dean blocked from managing SE course offering
        assertEquals(403, assertThrows(AuthException.class, () -> catalogSvc.updateOfferingStatus(
                seed.otherDeanId(), csDeanRoles, String.valueOf(offeringId), "OPEN")).status());
        assertEquals(403, assertThrows(AuthException.class, () -> catalogSvc.addCourse(
                seed.studentId(), studentRoles, String.valueOf(seed.seDeptId()), "STU101", "Nope", "3")).status());
        assertEquals(403, assertThrows(AuthException.class, () -> catalogSvc.addCourse(
                seed.instructorId(), instructorRoles, String.valueOf(seed.seDeptId()), "INS101", "Nope", "3")).status());

        // Overview + search query + program filter + active toggle
        catalogSvc.setCourseActive(seed.seDeanId(), seDeanRoles, String.valueOf(courseId), false);
        var ov = catalogSvc.overview(seDeanRoles, "Formal", seed.seProgramId());
        assertEquals(1, ((List<?>) ov.get("courses")).size());
        assertEquals(seed.seProgramId(), ov.get("selectedProgramId"));
        assertTrue((Boolean) ov.get("canWrite"));
    }
}
