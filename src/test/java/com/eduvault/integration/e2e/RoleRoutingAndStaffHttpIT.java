package com.eduvault.integration.e2e;

import com.eduvault.dao.MaterialDao;
import com.eduvault.dao.RoleDao;
import com.eduvault.dao.UserDao;
import com.eduvault.model.Role;
import com.eduvault.service.StaffStatsService;
import com.eduvault.testutil.ServletMocks.RequestMock;
import com.eduvault.testutil.ServletMocks.ResponseMock;
import com.eduvault.testutil.ServletMocks.SessionMock;
import com.eduvault.testutil.TestDatabase;
import com.eduvault.testutil.TestFixtures;
import com.eduvault.web.AccessFilter;
import com.eduvault.web.CsrfFilter;
import com.eduvault.web.HomeServlet;
import com.eduvault.web.LoginServlet;
import com.eduvault.web.RoleSwitchServlet;
import com.eduvault.web.StaffStatsServlet;
import com.eduvault.web.StudentServlet;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServlet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Full-stack HTTP filter -> servlet -> service -> DAO -> H2 DB tests covering:
 * - student-only, instructor-only, dean+instructor, student+instructor, no-role
 * - forbidden switch attempts, CSRF validation, unverified stop, stale session role fallback
 * - scoped read-only staff statistics isolation
 */
class RoleRoutingAndStaffHttpIT {

    private final CsrfFilter csrfFilter = new CsrfFilter();
    private final AccessFilter accessFilter = new AccessFilter();
    private TestFixtures.AcademicSeed seed;

    @BeforeEach
    void setup() throws Exception {
        TestDatabase.reset();
        try (Connection c = TestDatabase.openVerifiedConnection()) {
            seed = TestFixtures.seedStandardUniverse(c);
            // Add an extra course in CS (otherDept) with a PENDING material to verify dean/instructor scope isolation
            int csCourse = TestFixtures.insertCourse(c, seed.otherDeptId(), "CS201", "Algorithms", 4);
            int csMat = TestFixtures.insertMaterial(c, csCourse, "THIRD_PARTY_NOTES", "CS Notes", "https://example.com/cs", seed.otherDeanId());
            new MaterialDao().updateStatusAndOfficial(c, csMat, "APPROVED", false, seed.otherDeanId());

            // Add 1 approved and 1 pending material to SE301 (instructor's offering & SE dean's department)
            int se301Approved = TestFixtures.insertMaterial(c, seed.se301Id(), "OFFICIAL_MODULE", "SE301 Module", "https://example.com/se301", seed.seDeanId());
            new MaterialDao().updateStatusAndOfficial(c, se301Approved, "APPROVED", true, seed.seDeanId());
            TestFixtures.insertMaterial(c, seed.se301Id(), "PAST_MID_EXAM", "SE301 Mid", "https://example.com/mid", seed.studentId());

            // Add 1 pending material to SE101 (SE dean's department, NOT instructor's offering)
            TestFixtures.insertMaterial(c, seed.se101Id(), "THIRD_PARTY_NOTES", "SE101 Notes", "https://example.com/se101", seed.studentId());
        }
    }

    @Test
    void studentOnlyRedirectsToStudentDashboardAndIsBlockedFromStaffAndRoleSwitch() throws Exception {
        SessionMock sess = loginExpectRedirect("student@test.eduvault.local", TestFixtures.DEFAULT_TEST_PASSWORD, "/eduvault/student");
        assertEquals("student", sess.attrs.get("activeRole"));

        ResponseMock homeRes = dispatchProtected(new HomeServlet(), new RequestMock("GET", "/home", null, sess));
        assertEquals("/eduvault/student", homeRes.redirectedTo.get());

        RequestMock studentReq = new RequestMock("GET", "/student", null, sess);
        assertEquals(200, dispatchProtected(new StudentServlet(), studentReq).status.get());
        assertEquals(List.of(Role.STUDENT), studentReq.attrs.get("roles"));

        // Student cannot access staff stats
        RequestMock staffReq = new RequestMock("GET", "/staff", null, sess);
        ResponseMock staffRes = dispatchProtected(new StaffStatsServlet(), staffReq);
        assertEquals(403, staffRes.status.get());
        assertEquals("/WEB-INF/views/forbidden.jsp", staffReq.forwardedTo.get());

        // Student attempting to switch to an unheld role gets 403 and last_role remains student
        RequestMock badSwitch = new RequestMock("POST", "/role/switch", null, sess)
                .withParam("csrf", csrf(sess))
                .withParam("role", "department_dean");
        ResponseMock badSwitchRes = dispatchProtected(new RoleSwitchServlet(), badSwitch);
        assertEquals(403, badSwitchRes.status.get());
        assertEquals("/WEB-INF/views/forbidden.jsp", badSwitch.forwardedTo.get());
        assertEquals("student", sess.attrs.get("activeRole"));
        assertEquals(Role.STUDENT, persistedLastRole("student@test.eduvault.local"));

        // Missing CSRF on role/switch is rejected by CsrfFilter
        RequestMock noCsrf = new RequestMock("POST", "/role/switch", null, sess)
                .withParam("role", "student");
        ResponseMock noCsrfRes = dispatchProtected(new RoleSwitchServlet(), noCsrf);
        assertEquals(403, noCsrfRes.status.get());
    }

    @Test
    void instructorOnlyRedirectsToStaffWithOfferingScopedStatsAndIsBlockedFromStudent() throws Exception {
        SessionMock sess = loginExpectRedirect("instructor@test.eduvault.local", TestFixtures.DEFAULT_TEST_PASSWORD, "/eduvault/staff");
        assertEquals("instructor", sess.attrs.get("activeRole"));

        RequestMock staffReq = new RequestMock("GET", "/staff", null, sess);
        ResponseMock staffRes = dispatchProtected(new StaffStatsServlet(), staffReq);
        assertEquals(200, staffRes.status.get());
        assertEquals("/WEB-INF/views/staff-stats.jsp", staffReq.forwardedTo.get());

        StaffStatsService.StaffOverview overview = (StaffStatsService.StaffOverview) staffReq.attrs.get("overview");
        assertEquals(Role.INSTRUCTOR, overview.role());
        // Instructor has 1 offering (SE301): 1 approved, 1 pending on SE301; excludes SE101 pending & CS201 approved
        assertEquals(1L, cardValue(overview, "Assigned Offerings"));
        assertEquals(1L, cardValue(overview, "Published Materials"));
        assertEquals(1L, cardValue(overview, "Pending Materials"));

        // Instructor-only cannot open /student
        RequestMock stuReq = new RequestMock("GET", "/student", null, sess);
        ResponseMock stuRes = dispatchProtected(new StudentServlet(), stuReq);
        assertEquals(403, stuRes.status.get());
        assertEquals("/WEB-INF/views/forbidden.jsp", stuReq.forwardedTo.get());
    }

    @Test
    void deanPlusInstructorUsesPrioritySwitchesPersistsRemembersAndFallsBackWhenRevoked() throws Exception {
        try (Connection c = TestDatabase.openVerifiedConnection()) {
            TestFixtures.grantRole(c, seed.seDeanId(), Role.INSTRUCTOR, seed.se301OfferingId(), seed.collegeAdminId());
        }

        // First login: default priority picks DEPARTMENT_DEAN over INSTRUCTOR
        SessionMock sess1 = loginExpectRedirect("sedean@test.eduvault.local", TestFixtures.DEFAULT_TEST_PASSWORD, "/eduvault/staff");
        assertEquals("department_dean", sess1.attrs.get("activeRole"));

        RequestMock deanStaffReq = new RequestMock("GET", "/staff", null, sess1);
        assertEquals(200, dispatchProtected(new StaffStatsServlet(), deanStaffReq).status.get());
        StaffStatsService.StaffOverview deanView = (StaffStatsService.StaffOverview) deanStaffReq.attrs.get("overview");
        assertEquals(Role.DEPARTMENT_DEAN, deanView.role());
        // SE department has 2 courses (SE101, SE301), 1 approved, 2 pending (1 on SE301, 1 on SE101); CS201 excluded
        assertEquals(2L, cardValue(deanView, "Department Courses"));
        assertEquals(1L, cardValue(deanView, "Approved Materials"));
        assertEquals(2L, cardValue(deanView, "Pending Reviews"));

        // Switch to INSTRUCTOR via POST /role/switch
        RequestMock switchReq = new RequestMock("POST", "/role/switch", null, sess1)
                .withParam("csrf", csrf(sess1))
                .withParam("role", "instructor");
        ResponseMock switchRes = dispatchProtected(new RoleSwitchServlet(), switchReq);
        assertEquals("/eduvault/staff", switchRes.redirectedTo.get());
        assertEquals("instructor", sess1.attrs.get("activeRole"));
        assertEquals(Role.INSTRUCTOR, persistedLastRole("sedean@test.eduvault.local"));

        RequestMock insStaffReq = new RequestMock("GET", "/staff", null, sess1);
        dispatchProtected(new StaffStatsServlet(), insStaffReq);
        StaffStatsService.StaffOverview insView = (StaffStatsService.StaffOverview) insStaffReq.attrs.get("overview");
        assertEquals(Role.INSTRUCTOR, insView.role());
        assertEquals(1L, cardValue(insView, "Pending Materials")); // only SE301, not SE101

        // New login remembers INSTRUCTOR
        SessionMock sess2 = loginExpectRedirect("sedean@test.eduvault.local", TestFixtures.DEFAULT_TEST_PASSWORD, "/eduvault/staff");
        assertEquals("instructor", sess2.attrs.get("activeRole"));

        // Revoke INSTRUCTOR in DB while sess2 still holds activeRole="instructor"
        try (Connection c = TestDatabase.openVerifiedConnection()) {
            int instructorAssignId = findAssignmentId(c, seed.seDeanId(), "instructor");
            new RoleDao().revoke(c, instructorAssignId, seed.collegeAdminId());
        }

        // Next request re-checks DB, clears stale session role, and falls back to DEPARTMENT_DEAN
        RequestMock afterRevokeReq = new RequestMock("GET", "/staff", null, sess2);
        assertEquals(200, dispatchProtected(new StaffStatsServlet(), afterRevokeReq).status.get());
        assertEquals("department_dean", sess2.attrs.get("activeRole"));
        StaffStatsService.StaffOverview fallbackView = (StaffStatsService.StaffOverview) afterRevokeReq.attrs.get("overview");
        assertEquals(Role.DEPARTMENT_DEAN, fallbackView.role());
    }

    @Test
    void studentPlusInstructorCrossPortalSwitchingPersistsAndRejectsAfterRevoke() throws Exception {
        try (Connection c = TestDatabase.openVerifiedConnection()) {
            TestFixtures.grantRole(c, seed.studentId(), Role.INSTRUCTOR, seed.se301OfferingId(), seed.seDeanId());
        }

        // Priority picks STUDENT first
        SessionMock sess1 = loginExpectRedirect("student@test.eduvault.local", TestFixtures.DEFAULT_TEST_PASSWORD, "/eduvault/student");
        assertEquals("student", sess1.attrs.get("activeRole"));

        // Switch to INSTRUCTOR -> /staff
        ResponseMock sw1 = dispatchProtected(new RoleSwitchServlet(), new RequestMock("POST", "/role/switch", null, sess1)
                .withParam("csrf", csrf(sess1))
                .withParam("role", "instructor"));
        assertEquals("/eduvault/staff", sw1.redirectedTo.get());
        assertEquals(Role.INSTRUCTOR, persistedLastRole("student@test.eduvault.local"));

        // Fresh login remembers INSTRUCTOR -> goes directly to /staff!
        SessionMock sess2 = loginExpectRedirect("student@test.eduvault.local", TestFixtures.DEFAULT_TEST_PASSWORD, "/eduvault/staff");
        assertEquals("instructor", sess2.attrs.get("activeRole"));

        // Revoke INSTRUCTOR while session activeRole = "instructor"
        try (Connection c = TestDatabase.openVerifiedConnection()) {
            int insAssignId = findAssignmentId(c, seed.studentId(), "instructor");
            new RoleDao().revoke(c, insAssignId, seed.seDeanId());
        }

        // Hitting /staff now gets 403 because user has no remaining staff role!
        RequestMock staleStaffReq = new RequestMock("GET", "/staff", null, sess2);
        ResponseMock staleStaffRes = dispatchProtected(new StaffStatsServlet(), staleStaffReq);
        assertEquals(403, staleStaffRes.status.get());
        assertEquals("/WEB-INF/views/forbidden.jsp", staleStaffReq.forwardedTo.get());

        // Hitting /home falls back cleanly to /student
        ResponseMock homeFallback = dispatchProtected(new HomeServlet(), new RequestMock("GET", "/home", null, sess2));
        assertEquals("/eduvault/student", homeFallback.redirectedTo.get());
        assertEquals("student", sess2.attrs.get("activeRole"));
    }

    @Test
    void zeroRoleAndUnverifiedUsersDoNotRedirectLoop() throws Exception {
        int unverifiedId;
        try (Connection c = TestDatabase.openVerifiedConnection()) {
            TestFixtures.insertVerifiedUser(c, "noroles@test.eduvault.local", "No Roles User",
                    TestFixtures.DEFAULT_TEST_PASSWORD, seed.collegeId(), seed.seDeptId(), null, null);
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO users (email, full_name, password_hash, active, email_verified_at) VALUES (?, ?, ?, TRUE, NULL)",
                    java.sql.Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, "unverified@test.eduvault.local");
                ps.setString(2, "Unverified User");
                ps.setString(3, com.eduvault.util.Passwords.hash(TestFixtures.DEFAULT_TEST_PASSWORD));
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    unverifiedId = keys.getInt(1);
                }
            }
            TestFixtures.grantRole(c, unverifiedId, Role.STUDENT, seed.seDeptId(), seed.seDeanId());
        }

        // Zero-role login -> 403 forbidden.jsp directly, no redirect
        SessionMock zeroSess = new SessionMock();
        LoginServlet loginServlet = new LoginServlet();
        dispatchPublic(loginServlet, new RequestMock("GET", "/login", null, zeroSess));
        RequestMock zeroPost = new RequestMock("POST", "/login", null, zeroSess)
                .withParam("csrf", csrf(zeroSess))
                .withParam("email", "noroles@test.eduvault.local")
                .withParam("password", TestFixtures.DEFAULT_TEST_PASSWORD);
        ResponseMock zeroRes = dispatchPublic(loginServlet, zeroPost);
        assertEquals(403, zeroRes.status.get());
        assertNull(zeroRes.redirectedTo.get(), "Zero-role user must not receive a redirect");
        assertEquals(Boolean.TRUE, zeroPost.attrs.get("noRoles"));
        assertEquals("/WEB-INF/views/forbidden.jsp", zeroPost.forwardedTo.get());

        // Zero-role hitting /home, /student, /staff -> 403 forbidden.jsp without loop
        for (String path : List.of("/home", "/student", "/staff")) {
            RequestMock r = new RequestMock("GET", path, null, zeroSess);
            ResponseMock res = dispatchProtected(new HomeServlet(), r);
            assertEquals(403, res.status.get(), "Expected 403 on " + path + " for 0-role user");
            assertNull(res.redirectedTo.get());
            assertEquals("/WEB-INF/views/forbidden.jsp", r.forwardedTo.get());
        }

        // Unverified account stopped BEFORE any role redirect -> invalidated & sent to /login
        SessionMock unvSess = new SessionMock();
        unvSess.attrs.put("userId", unverifiedId);
        ResponseMock unvRes = dispatchProtected(new HomeServlet(), new RequestMock("GET", "/home", null, unvSess));
        assertEquals("/eduvault/login", unvRes.redirectedTo.get());
        assertTrue(unvSess.invalidated);
    }

    @Test
    void collegeAndSystemAdminsSeeScopedReadOnlyOverview() throws Exception {
        SessionMock colSess = loginExpectRedirect("collegeadmin@test.eduvault.local", TestFixtures.DEFAULT_TEST_PASSWORD, "/eduvault/staff");
        RequestMock colReq = new RequestMock("GET", "/staff", null, colSess);
        assertEquals(200, dispatchProtected(new StaffStatsServlet(), colReq).status.get());
        StaffStatsService.StaffOverview colView = (StaffStatsService.StaffOverview) colReq.attrs.get("overview");
        assertEquals(Role.COLLEGE_ADMIN, colView.role());
        assertEquals(2L, cardValue(colView, "Departments"));
        assertEquals(2L, cardValue(colView, "Published Materials"));

        SessionMock sysSess = loginExpectRedirect("sysadmin@test.eduvault.local", TestFixtures.DEFAULT_TEST_PASSWORD, "/eduvault/staff");
        RequestMock sysReq = new RequestMock("GET", "/staff", null, sysSess);
        assertEquals(200, dispatchProtected(new StaffStatsServlet(), sysReq).status.get());
        StaffStatsService.StaffOverview sysView = (StaffStatsService.StaffOverview) sysReq.attrs.get("overview");
        assertEquals(Role.SYSTEM_ADMIN, sysView.role());
        assertEquals(4L, cardValue(sysView, "Total Materials"));
        assertEquals(2L, cardValue(sysView, "Pending Reviews"));
    }

    private SessionMock loginExpectRedirect(String email, String password, String expectedRedirect) throws Exception {
        SessionMock sess = new SessionMock();
        LoginServlet loginServlet = new LoginServlet();
        dispatchPublic(loginServlet, new RequestMock("GET", "/login", null, sess));
        ResponseMock res = dispatchPublic(loginServlet, new RequestMock("POST", "/login", null, sess)
                .withParam("csrf", csrf(sess))
                .withParam("email", email)
                .withParam("password", password));
        assertEquals(expectedRedirect, res.redirectedTo.get(), "Unexpected login redirect for " + email);
        assertNotEquals("/eduvault/home", res.redirectedTo.get());
        return sess;
    }

    private ResponseMock dispatchPublic(HttpServlet servlet, RequestMock req) throws Exception {
        ResponseMock res = new ResponseMock();
        FilterChain chain = (r, s) -> servlet.service(r, s);
        csrfFilter.doFilter(req.request, res.response, chain);
        return res;
    }

    private ResponseMock dispatchProtected(HttpServlet servlet, RequestMock req) throws Exception {
        ResponseMock res = new ResponseMock();
        FilterChain inner = (r, s) -> servlet.service(r, s);
        FilterChain outer = (r, s) -> accessFilter.doFilter(r, s, inner);
        csrfFilter.doFilter(req.request, res.response, outer);
        return res;
    }

    private static String csrf(SessionMock sess) {
        return String.valueOf(sess.attrs.get("csrf"));
    }

    private static long cardValue(StaffStatsService.StaffOverview overview, String label) {
        return overview.cards().stream()
                .filter(c -> label.equals(c.label()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Missing stat card: " + label))
                .value();
    }

    private static Role persistedLastRole(String email) throws Exception {
        try (Connection c = TestDatabase.openVerifiedConnection()) {
            UserDao uDao = new UserDao();
            int id = uDao.findByEmail(c, email).orElseThrow().id();
            return uDao.findLastRole(c, id).orElse(null);
        }
    }

    private static int findAssignmentId(Connection c, int userId, String roleCode) throws Exception {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id FROM role_assignments WHERE user_id = ? AND role = ? AND revoked_at IS NULL")) {
            ps.setInt(1, userId);
            ps.setString(2, roleCode);
            try (ResultSet rs = ps.executeQuery()) {
                assertTrue(rs.next(), "Expected active role assignment " + roleCode);
                return rs.getInt(1);
            }
        }
    }
}
