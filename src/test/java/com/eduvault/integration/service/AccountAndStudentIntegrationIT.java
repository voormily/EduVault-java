package com.eduvault.integration.service;

import com.eduvault.service.AccountService;
import com.eduvault.service.AuthException;
import com.eduvault.service.MaterialService;
import com.eduvault.service.StudentService;
import com.eduvault.testutil.ServletMocks;
import com.eduvault.testutil.ServletMocks.SessionMock;
import com.eduvault.testutil.TestDatabase;
import com.eduvault.testutil.TestFixtures;
import com.eduvault.web.SessionRegistry;
import jakarta.servlet.http.HttpSessionEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AccountAndStudentIntegrationIT {

    private final StudentService studentSvc = new StudentService();
    private final AccountService accountSvc = new AccountService();
    private final MaterialService materialSvc = new MaterialService();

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
    void studentDashboardResolvesCurrentTermCoursesNewestMaterialsAndRecentSubmissions() throws Exception {
        try (Connection c = TestDatabase.openVerifiedConnection()) {
            int approvedId = TestFixtures.insertMaterial(c, seed.se301Id(), "VIDEO_LINK",
                    "Architecture Overview Video", "https://example.edu/arch", seed.instructorId());
            var deanRoles = TestFixtures.activeRoles(c, seed.seDeanId());
            materialSvc.reviewDecision(seed.seDeanId(), deanRoles, String.valueOf(approvedId), true, "Great");

            // Pending submission from student should appear in recentSubmissions, NOT newestMaterials
            materialSvc.submit(seed.studentId(), String.valueOf(seed.se101Id()), "VIDEO_LINK",
                    "My Pending Video", null, null, null, "https://example.edu/pend", null, null, ServletMocks.servletContext());
        }

        // Student entryYear=2024 & current term=2026/2027 Sem 1 -> Year 3 Sem 1 (SEng3041!)
        Map<String, Object> dash = studentSvc.dashboard(seed.studentId());
        String termLabel = String.valueOf(dash.get("termLabel"));
        assertTrue(termLabel.contains("Year 3"));
        List<Map<String, Object>> termCourses = (List<Map<String, Object>>) dash.get("termCourses");
        assertEquals(1, termCourses.size());
        assertEquals("SENG3041", termCourses.get(0).get("courseCode"));

        List<Map<String, Object>> newest = (List<Map<String, Object>>) dash.get("newestMaterials");
        assertEquals(1, newest.size());
        assertEquals("Architecture Overview Video", newest.get(0).get("title"));

        List<Map<String, Object>> mine = (List<Map<String, Object>>) dash.get("recentSubmissions");
        assertEquals(1, mine.size());
        assertEquals("PENDING", mine.get(0).get("status"));

        Map<String, Object> courseView = studentSvc.course(String.valueOf(seed.se301Id()));
        assertEquals(1, courseView.get("totalMaterials"));
        assertEquals(404, assertThrows(AuthException.class, () -> studentSvc.course("99999")).status());
    }

    @Test
    void accountProfileUpdateAndPasswordChangePersistAndInvalidateOtherSessions() throws Exception {
        String updated = accountSvc.updateFullName(seed.studentId(), "Dawit Tesfaye");
        assertEquals("Dawit Tesfaye", updated);
        assertEquals("Dawit Tesfaye", studentSvc.studentProfileSummary(seed.studentId()).get("fullName"));

        SessionRegistry registry = new SessionRegistry();
        SessionMock keepSess = new SessionMock();
        keepSess.id.set("keep-session");
        keepSess.attrs.put("userId", seed.studentId());
        SessionMock otherSess = new SessionMock();
        otherSess.id.set("other-session");
        otherSess.attrs.put("userId", seed.studentId());
        registry.sessionCreated(new HttpSessionEvent(keepSess.session));
        registry.sessionCreated(new HttpSessionEvent(otherSess.session));

        accountSvc.changePassword(seed.studentId(), TestFixtures.DEFAULT_TEST_PASSWORD,
                "BrandNew!Pass2026", "BrandNew!Pass2026", "keep-session");

        assertFalse(keepSess.invalidated);
        assertTrue(otherSess.invalidated);
        assertThrows(AuthException.class, () -> accountSvc.changePassword(
                seed.studentId(), TestFixtures.DEFAULT_TEST_PASSWORD, "Another123!", "Another123!", "keep-session"));
    }
}
