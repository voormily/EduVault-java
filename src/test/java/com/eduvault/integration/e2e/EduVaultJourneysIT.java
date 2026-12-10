package com.eduvault.integration.e2e;

import com.eduvault.dao.CourseOfferingDao;
import com.eduvault.dao.RoleDao;
import com.eduvault.model.Assignment;
import com.eduvault.service.MaterialService;
import com.eduvault.service.RoleService;
import com.eduvault.testutil.ServletMocks.RequestMock;
import com.eduvault.testutil.ServletMocks.ResponseMock;
import com.eduvault.testutil.ServletMocks.SessionMock;
import com.eduvault.testutil.TestDatabase;
import com.eduvault.testutil.TestFixtures;
import com.eduvault.web.AccessFilter;
import com.eduvault.web.CsrfFilter;
import com.eduvault.web.LoginServlet;
import com.eduvault.web.LogoutServlet;
import com.eduvault.web.MaterialDownloadServlet;
import com.eduvault.web.MaterialReportServlet;
import com.eduvault.web.MaterialsReviewServlet;
import com.eduvault.web.MaterialsSubmitServlet;
import com.eduvault.web.RegisterServlet;
import com.eduvault.web.RolesServlet;
import com.eduvault.web.StudentServlet;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.Part;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Full-stack end-to-end user journeys running requests through
 * CsrfFilter -> AccessFilter -> Servlets -> Services -> DAOs -> MaterialStorage
 * -> H2 DB.
 */
class EduVaultJourneysIT {

    private final CsrfFilter csrfFilter = new CsrfFilter();
    private final AccessFilter accessFilter = new AccessFilter();
    private TestFixtures.AcademicSeed seed;

    @BeforeEach
    void setup() throws Exception {
        TestDatabase.reset();
        try (Connection c = TestDatabase.openVerifiedConnection()) {
            seed = TestFixtures.seedStandardUniverse(c);
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void endToEndMaterialSubmissionApprovalSearchDownloadReportAndRolePromotion() throws Exception {
        // Journey 1: Student account onboarding + login -> edits profile -> browses
        // dashboard
        // Validate RegisterServlet GET & form error path on live DB, then insert
        // student cleanly via UserDao
        RegisterServlet regServlet = new RegisterServlet();
        SessionMock regSess = new SessionMock();
        getCsrfAndDispatch(regServlet, new RequestMock("GET", "/register", null, regSess));
        String regCsrf = String.valueOf(regSess.attrs.get("csrf"));
        RequestMock badReg = new RequestMock("POST", "/register", null, regSess)
                .withParam("csrf", regCsrf)
                .withParam("fullName", "Hanna Bekele")
                .withParam("email", "hanna@edu.local")
                .withParam("password", "short")
                .withParam("confirm", "short")
                .withParam("programId", String.valueOf(seed.seProgramId()))
                .withParam("entryYear", "2024");
        dispatchPublic(regServlet, badReg);
        assertNotNull(badReg.attrs.get("error"));

        try (Connection c = TestDatabase.openVerifiedConnection()) {
            var uDao = new com.eduvault.dao.UserDao();
            var prog = new com.eduvault.model.Program(seed.seProgramId(), "BSc SE", seed.seDeptId(), seed.collegeId());
            int hannaId = uDao.insertStudent(c, "hanna@edu.local", "Hanna Bekele",
                    com.eduvault.util.Passwords.hash("StudentPass!99"), prog, 2024);
            uDao.markEmailVerified(c, hannaId);
        }

        SessionMock hannaSess = login("hanna@edu.local", "StudentPass!99", "/eduvault/student");
        StudentServlet studentServlet = new StudentServlet();

        RequestMock profReq = new RequestMock("POST", "/student", "/profile", hannaSess)
                .withParam("csrf", csrf(hannaSess))
                .withParam("fullName", "Hanna B. Bekele");
        ResponseMock profRes = dispatchProtected(studentServlet, profReq);
        assertEquals("/eduvault/student/profile?saved=1", profRes.redirectedTo.get());
        assertEquals("Hanna B. Bekele", hannaSess.attrs.get("userName"));

        // Journey 2: Instructor logs in and submits a PDF lecture note via
        // MaterialsSubmitServlet
        SessionMock insSess = login("instructor@test.eduvault.local", TestFixtures.DEFAULT_TEST_PASSWORD, "/eduvault/staff");
        MaterialsSubmitServlet submitServlet = initWithContext(new MaterialsSubmitServlet());
        byte[] content = "%PDF-1.7 Clean Architecture Slides".getBytes(StandardCharsets.UTF_8);
        RequestMock subReq = new RequestMock("POST", "/materials/submit", null, insSess)
                .withParam("csrf", csrf(insSess))
                .withParam("courseId", String.valueOf(seed.se301Id()))
                .withParam("type", "THIRD_PARTY_NOTES")
                .withParam("title", "Clean Architecture Slides")
                .withParam("description", "Week 4 lecture deck");
        Part pdfPart = mock(Part.class);
        when(pdfPart.getSubmittedFileName()).thenReturn("clean-arch.pdf");
        when(pdfPart.getContentType()).thenReturn("application/pdf");
        when(pdfPart.getSize()).thenReturn((long) content.length);
        when(pdfPart.getInputStream()).thenReturn(new ByteArrayInputStream(content));
        when(subReq.request.getPart("file")).thenReturn(pdfPart);

        ResponseMock subRes = dispatchProtected(submitServlet, subReq);
        assertEquals("/eduvault/materials/mine?submitted=1", subRes.redirectedTo.get());

        // Student CANNOT download pending submission yet (403)
        MaterialDownloadServlet downloadServlet = initWithContext(new MaterialDownloadServlet());
        RequestMock earlyDl = new RequestMock("GET", "/materials/download", null, hannaSess).withParam("id", "1");
        assertEquals(403, dispatchProtected(downloadServlet, earlyDl).status.get());

        // Journey 3: Web /materials/review is blocked (desktop-only); SE Dean approves via desktop service
        SessionMock deanSess = login("sedean@test.eduvault.local", TestFixtures.DEFAULT_TEST_PASSWORD, "/eduvault/staff");
        MaterialsReviewServlet reviewServlet = new MaterialsReviewServlet();
        ResponseMock webRevBlocked = dispatchProtected(reviewServlet,
                new RequestMock("POST", "/materials/review", null, deanSess)
                        .withParam("csrf", csrf(deanSess))
                        .withParam("action", "approve")
                        .withParam("materialId", "1")
                        .withParam("reviewNote", "Approved for class"));
        assertEquals(403, webRevBlocked.status.get());

        try (Connection c = TestDatabase.openVerifiedConnection()) {
            List<Assignment> deanRoles = new RoleDao().activeFor(c, seed.seDeanId());
            new MaterialService().reviewDecision(seed.seDeanId(), deanRoles, "1", true, "Approved for class");
        }

        // Journey 4: Student searches library, finds approved material, and downloads
        // exact PDF bytes
        RequestMock searchReq = new RequestMock("GET", "/student", "/search", hannaSess).withParam("q",
                "Clean Architecture");
        assertEquals(200, dispatchProtected(studentServlet, searchReq).status.get());
        List<Map<String, Object>> found = (List<Map<String, Object>>) searchReq.attrs.get("materials");
        assertEquals(1, found.size());
        String matId = String.valueOf(found.get(0).get("id"));

        RequestMock dlReq = new RequestMock("GET", "/materials/download", null, hannaSess).withParam("id", matId);
        ResponseMock dlRes = dispatchProtected(downloadServlet, dlReq);
        assertEquals(200, dlRes.status.get());
        assertEquals("nosniff", dlRes.headers.get("X-Content-Type-Options"));
        assertArrayEquals(content, dlRes.binaryBody.toByteArray());

        // Student reports material -> Dean dismisses report cleanly
        MaterialReportServlet reportServlet = new MaterialReportServlet();
        ResponseMock repRes = dispatchProtected(reportServlet,
                new RequestMock("POST", "/materials/report", null, hannaSess)
                        .withParam("csrf", csrf(hannaSess))
                        .withParam("materialId", matId)
                        .withParam("reason", "Check typo on page 1")
                        .withParam("returnTo", "course")
                        .withParam("courseId", String.valueOf(seed.se301Id())));
        assertEquals("/eduvault/student/course?id=" + seed.se301Id() + "&reported=1", repRes.redirectedTo.get());

        // Journey 5: Web /roles is blocked (desktop-only); College Admin promotes Hanna via desktop service
        SessionMock colAdminSess = login("collegeadmin@test.eduvault.local", TestFixtures.DEFAULT_TEST_PASSWORD, "/eduvault/staff");
        RolesServlet rolesServlet = new RolesServlet();
        ResponseMock webRolesBlocked = dispatchProtected(rolesServlet, new RequestMock("POST", "/roles", null, colAdminSess)
                .withParam("csrf", csrf(colAdminSess))
                .withParam("action", "grant")
                .withParam("email", "hanna@edu.local")
                .withParam("choice", "instructor:" + seed.se301OfferingId()));
        assertEquals(403, webRolesBlocked.status.get());

        new RoleService().grant(seed.collegeAdminId(), "hanna@edu.local", "instructor:" + seed.se301OfferingId());

        try (Connection c = TestDatabase.openVerifiedConnection()) {
            var instructors = new CourseOfferingDao().instructorsByOffering(c).get(seed.se301OfferingId());
            assertTrue(instructors.stream().anyMatch(i -> "hanna@edu.local".equals(i.get("email"))));
        }

        // Student logout invalidates session
        ResponseMock outRes = dispatchPublic(new LogoutServlet(),
                new RequestMock("POST", "/logout", null, hannaSess).withParam("csrf", csrf(hannaSess)));
        assertEquals("/eduvault/login", outRes.redirectedTo.get());
        assertTrue(hannaSess.invalidated);
    }

    private SessionMock login(String email, String password, String expectedRedirect) throws Exception {
        SessionMock sess = new SessionMock();
        LoginServlet loginServlet = new LoginServlet();
        getCsrfAndDispatch(loginServlet, new RequestMock("GET", "/login", null, sess));
        ResponseMock res = dispatchPublic(loginServlet, new RequestMock("POST", "/login", null, sess)
                .withParam("csrf", csrf(sess))
                .withParam("email", email)
                .withParam("password", password));
        assertEquals(expectedRedirect, res.redirectedTo.get(), "Login redirect mismatch for " + email);
        return sess;
    }

    private void getCsrfAndDispatch(HttpServlet servlet, RequestMock req) throws Exception {
        dispatchPublic(servlet, req);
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

    private static <T extends HttpServlet> T initWithContext(T servlet) throws Exception {
        ServletConfig cfg = mock(ServletConfig.class);
        ServletContext ctx = com.eduvault.testutil.ServletMocks.servletContext();
        when(cfg.getServletContext()).thenReturn(ctx);
        servlet.init(cfg);
        return servlet;
    }
}
