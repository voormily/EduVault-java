package com.eduvault.integration.service;

import com.eduvault.model.Assignment;
import com.eduvault.service.AuthException;
import com.eduvault.service.MaterialService;
import com.eduvault.testutil.ServletMocks;
import com.eduvault.testutil.TestDatabase;
import com.eduvault.testutil.TestFixtures;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.Part;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Verifies submission rules, file uploads, duplicate SHA-256 blocking,
 * review permissions, course delegation, lifecycle states, and reports.
 */
class MaterialWorkflowIntegrationIT {

    private final MaterialService service = new MaterialService();
    private final ServletContext context = ServletMocks.servletContext();

    private TestFixtures.AcademicSeed seed;
    private List<Assignment> sysRoles;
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
            seDeanRoles = TestFixtures.activeRoles(c, seed.seDeanId());
            csDeanRoles = TestFixtures.activeRoles(c, seed.otherDeanId());
            instructorRoles = TestFixtures.activeRoles(c, seed.instructorId());
            studentRoles = TestFixtures.activeRoles(c, seed.studentId());
        }
    }

    @Test
    void uploadValidationDuplicateDetectionAndPendingVisibilityPermissions() throws Exception {
        byte[] pdfBytes = "%PDF-1.7 Architecture Summary".getBytes(StandardCharsets.UTF_8);
        Part pdfPart = mockPart("arch.pdf", "application/pdf", pdfBytes);

        // Student submits PDF -> stored as PENDING outside webroot
        int matId = service.submit(seed.studentId(), String.valueOf(seed.se301Id()),
                "THIRD_PARTY_NOTES", "Architecture Summary", "Week 1-3",
                pdfPart, null, null, null, null, context);

        // Duplicate SHA-256 on same course is rejected
        Part dupPart = mockPart("copy.pdf", "application/pdf", pdfBytes);
        assertThrows(AuthException.class, () -> service.submit(seed.studentId(), String.valueOf(seed.se301Id()),
                "THIRD_PARTY_NOTES", "Copy", null, dupPart, null, null, null, null, context));

        // VIDEO_LINK with file rejected
        Part vidWithFile = mockPart("clip.pdf", "application/pdf", "%PDF".getBytes(StandardCharsets.UTF_8));
        assertThrows(AuthException.class, () -> service.submit(seed.studentId(), String.valueOf(seed.se301Id()),
                "VIDEO_LINK", "Lecture Video", null, vidWithFile, null, "https://example.edu/v", null, null, context));

        // Submitter can view own PENDING item; unrelated CS Dean & un-delegated instructor cannot
        assertNotNull(service.getForView(seed.studentId(), studentRoles, matId));
        assertEquals(403, assertThrows(AuthException.class,
                () -> service.getForView(seed.otherDeanId(), csDeanRoles, matId)).status());
        assertEquals(403, assertThrows(AuthException.class,
                () -> service.prepareDownload(seed.instructorId(), instructorRoles, String.valueOf(matId), context)).status());
    }

    @Test
    void reviewDelegationOfficialRulesAndReportLifecycleWorkWithAuditLogs() throws Exception {
        byte[] notesBytes = "%PDF-1.7 Exam practice notes".getBytes(StandardCharsets.UTF_8);
        int examId = service.submit(seed.studentId(), String.valueOf(seed.se301Id()),
                "PAST_MID_EXAM", "2025 Midterm Paper", "Solved",
                mockPart("mid.pdf", "application/pdf", notesBytes), null, null, "2025/2026", "1", context);

        int officialId = service.submit(seed.studentId(), String.valueOf(seed.se301Id()),
                "OFFICIAL_MODULE", "Official Module 01", "Slides",
                null, "https://drive.google.com/drive/folders/abc", null, null, null, context);

        // Non-delegated instructor cannot approve exam
        assertEquals(403, assertThrows(AuthException.class, () -> service.reviewDecision(
                seed.instructorId(), instructorRoles, String.valueOf(examId), true, "ok")).status());

        // Delegation requires user to hold instructor role on offering of THAT course (se101 has no instructor -> fails)
        assertThrows(AuthException.class, () -> service.grantDelegation(
                seed.seDeanId(), seDeanRoles, String.valueOf(seed.se101Id()), "instructor@test.eduvault.local"));

        // SE Dean delegates SE301 review to instructor
        int delId = service.grantDelegation(seed.seDeanId(), seDeanRoles,
                String.valueOf(seed.se301Id()), "instructor@test.eduvault.local");

        // Delegated instructor approves PAST_MID_EXAM, but CANNOT approve OFFICIAL_MODULE
        service.reviewDecision(seed.instructorId(), instructorRoles, String.valueOf(examId), true, "Verified");
        assertEquals(403, assertThrows(AuthException.class, () -> service.reviewDecision(
                seed.instructorId(), instructorRoles, String.valueOf(officialId), true, "Attempt")).status());

        // Submitter cannot self-approve
        int insOwnId = service.submit(seed.instructorId(), String.valueOf(seed.se301Id()),
                "VIDEO_LINK", "Own Video", null, null, null, "https://example.edu/video", null, null, context);
        assertEquals(403, assertThrows(AuthException.class, () -> service.reviewDecision(
                seed.instructorId(), instructorRoles, String.valueOf(insOwnId), true, "Self")).status());

        // Reject requires review note
        assertThrows(AuthException.class, () -> service.reviewDecision(
                seed.seDeanId(), seDeanRoles, String.valueOf(insOwnId), false, "   "));
        service.reviewDecision(seed.seDeanId(), seDeanRoles, String.valueOf(insOwnId), false, "Wrong audio track");

        // Only SE Dean approves OFFICIAL_MODULE -> is_official=true; SystemAdmin cannot approve
        assertEquals(403, assertThrows(AuthException.class, () -> service.reviewDecision(
                seed.systemAdminId(), sysRoles, String.valueOf(officialId), true, "Sys")).status());
        service.reviewDecision(seed.seDeanId(), seDeanRoles, String.valueOf(officialId), true, "Approved");

        // Delegated instructor cannot deprecate or mark official
        assertEquals(403, assertThrows(AuthException.class,
                () -> service.deprecate(seed.instructorId(), instructorRoles, String.valueOf(examId))).status());

        // Student downloads approved exam cleanly
        var payload = service.prepareDownload(seed.studentId(), studentRoles, String.valueOf(examId), context);
        assertEquals("mid.pdf", payload.downloadFilename());

        // Student reports official material -> SE Dean deprecates via report -> SE Dean restores
        int repId = service.reportMaterial(seed.studentId(), String.valueOf(officialId), "Outdated syllabus link");
        service.resolveReport(seed.seDeanId(), seDeanRoles, String.valueOf(repId), true);
        assertEquals("DEPRECATED", service.getForView(seed.studentId(), studentRoles, officialId).get("status"));

        service.restore(seed.seDeanId(), seDeanRoles, String.valueOf(officialId));
        assertEquals("APPROVED", service.getForView(seed.studentId(), studentRoles, officialId).get("status"));

        // Mark non-official approved material as official (dean only) and reviewOverview checks
        service.markOfficial(seed.seDeanId(), seDeanRoles, String.valueOf(examId));
        assertEquals(403, assertThrows(AuthException.class,
                () -> service.markOfficial(seed.instructorId(), instructorRoles, String.valueOf(examId))).status());

        var deanQueue = service.reviewOverview(seed.seDeanId(), seDeanRoles);
        assertEquals(true, deanQueue.get("isDean"));
        assertFalse(((List<?>) deanQueue.get("managedItems")).isEmpty());

        var grouped = service.approvedByCourseGrouped(seed.se301Id());
        assertTrue(grouped.containsKey("PAST_MID_EXAM"));
        assertEquals(2, service.searchApproved("SEng3041").size());

        service.revokeDelegation(seed.seDeanId(), seDeanRoles, String.valueOf(delId));

        try (Connection c = TestDatabase.openVerifiedConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM activity_logs WHERE action LIKE 'material.%'");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            assertTrue(rs.getInt(1) >= 6, "Expected full material audit trail in activity_logs");
        }
    }

    private static Part mockPart(String filename, String mime, byte[] data) throws Exception {
        Part p = mock(Part.class);
        when(p.getSubmittedFileName()).thenReturn(filename);
        when(p.getContentType()).thenReturn(mime);
        when(p.getSize()).thenReturn((long) data.length);
        when(p.getInputStream()).thenReturn(new ByteArrayInputStream(data));
        return p;
    }
}
