package com.eduvault.unit.web;

import com.eduvault.model.Assignment;
import com.eduvault.model.Role;
import com.eduvault.model.Scope;
import com.eduvault.model.User;
import com.eduvault.service.AccountService;
import com.eduvault.service.AuthException;
import com.eduvault.service.MaterialService;
import com.eduvault.service.RoleService;
import com.eduvault.service.StudentService;
import com.eduvault.testutil.ServletMocks.RequestMock;
import com.eduvault.testutil.ServletMocks.ResponseMock;
import com.eduvault.testutil.ServletMocks.SessionMock;
import com.eduvault.web.AreaServlet;
import com.eduvault.web.HomeServlet;
import com.eduvault.web.LandingServlet;
import com.eduvault.web.MaterialDownloadServlet;
import com.eduvault.web.MaterialReportServlet;
import com.eduvault.web.MaterialsReviewServlet;
import com.eduvault.web.MyMaterialsServlet;
import com.eduvault.web.StudentServlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedConstruction;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PortalServletsTest {

    @TempDir
    Path tempDir;

    @Test
    void landingHomeAndAreaServletsForwardToExpectedViews() throws Exception {
        LandingServlet landing = new LandingServlet();
        RequestMock lReq = new RequestMock("GET", "", null, null);
        landing.service(lReq.request, new ResponseMock().response);
        assertEquals("/WEB-INF/views/landing.jsp", lReq.forwardedTo.get());

        User stu = new User(5, "stu@edu.local", "Student", "hash", true, true);
        List<Assignment> stuRoles = List.of(new Assignment(1, 5, Role.STUDENT, new Scope(2, 2, 1, "SE")));
        try (MockedConstruction<RoleService> rl = mockConstruction(RoleService.class, (svc, ctx) -> {
            when(svc.current(5)).thenReturn(java.util.Optional.of(new RoleService.Current(stu, stuRoles)));
            when(svc.lastRole(5)).thenReturn(java.util.Optional.empty());
        })) {
            HomeServlet home = new HomeServlet();
            SessionMock sess = new SessionMock();
            sess.attrs.put("userId", 5);
            RequestMock hReq = new RequestMock("GET", "/home", null, sess);
            ResponseMock hRes = new ResponseMock();
            home.service(hReq.request, hRes.response);
            assertEquals("/eduvault/student", hRes.redirectedTo.get());
        }

        AreaServlet area = new AreaServlet();
        RequestMock aReq = new RequestMock("GET", "/dean", null, null);
        area.service(aReq.request, new ResponseMock().response);
        assertEquals(Role.DEPARTMENT_DEAN, aReq.attrs.get("area"));
        assertEquals("/WEB-INF/views/area.jsp", aReq.forwardedTo.get());
    }

    @Test
    void studentServletRoutesDashboardCoursesCourseSearchProfileAndSettings() throws Exception {
        SessionMock sess = new SessionMock();
        sess.attrs.put("userId", 5);
        sess.attrs.put("userName", "Student One");

        try (MockedConstruction<StudentService> stSvc = mockConstruction(StudentService.class, (svc, ctx) -> {
            when(svc.dashboard(5)).thenReturn(Map.of("termLabel", "Y1S1"));
            when(svc.curriculum(5)).thenReturn(Map.of());
            when(svc.studentProfileSummary(5)).thenReturn(Map.of("fullName", "Student One"));
            when(svc.course("10")).thenReturn(Map.of("course", Map.of("id", 10, "code", "SE101")));
            when(svc.searchApproved("SE")).thenReturn(List.of());
        });
             MockedConstruction<AccountService> accSvc = mockConstruction(AccountService.class, (svc, ctx) -> {
                 when(svc.updateFullName(5, "Updated Name")).thenReturn("Updated Name");
                 doThrow(new AuthException("Current password is incorrect.", 400))
                         .when(svc).changePassword(eq(5), eq("wrong"), anyString(), anyString(), anyString());
             })) {
            StudentServlet servlet = new StudentServlet();

            RequestMock dashReq = new RequestMock("GET", "/student", null, sess);
            servlet.service(dashReq.request, new ResponseMock().response);
            assertEquals("dashboard", dashReq.attrs.get("activeNav"));
            assertEquals("/WEB-INF/views/student-dashboard.jsp", dashReq.forwardedTo.get());

            RequestMock coursesReq = new RequestMock("GET", "/student", "/courses", sess);
            servlet.service(coursesReq.request, new ResponseMock().response);
            assertEquals("/WEB-INF/views/student-courses.jsp", coursesReq.forwardedTo.get());

            RequestMock courseReq = new RequestMock("GET", "/student", "/course", sess).withParam("id", "10");
            servlet.service(courseReq.request, new ResponseMock().response);
            assertEquals("/WEB-INF/views/student-course.jsp", courseReq.forwardedTo.get());

            RequestMock profPost = new RequestMock("POST", "/student", "/profile", sess).withParam("fullName", "Updated Name");
            ResponseMock profRes = new ResponseMock();
            servlet.service(profPost.request, profRes.response);
            assertEquals("Updated Name", sess.attrs.get("userName"));
            assertEquals("/eduvault/student/profile?saved=1", profRes.redirectedTo.get());

            RequestMock setBad = new RequestMock("POST", "/student", "/settings", sess)
                    .withParam("currentPassword", "wrong").withParam("newPassword", "Pass1234!").withParam("confirmPassword", "Pass1234!");
            ResponseMock setBadRes = new ResponseMock();
            servlet.service(setBad.request, setBadRes.response);
            assertEquals(400, setBadRes.status.get());
            assertEquals("/WEB-INF/views/student-settings.jsp", setBad.forwardedTo.get());
        }
    }

    @Test
    void materialDownloadServletSetsSecurityHeadersAndForwards403ForForbidden() throws Exception {
        Path file = tempDir.resolve("sample.pdf");
        byte[] bytes = "%PDF-1.4 content".getBytes(StandardCharsets.UTF_8);
        Files.write(file, bytes);

        SessionMock sess = new SessionMock();
        sess.attrs.put("userId", 5);

        try (MockedConstruction<MaterialService> matSvc = mockConstruction(MaterialService.class, (svc, ctx) -> {
            when(svc.prepareDownload(eq(5), any(), eq("1"), any()))
                    .thenReturn(new MaterialService.DownloadPayload(file, "application/pdf", "notes.pdf", bytes.length));
            when(svc.prepareDownload(eq(5), any(), eq("99"), any()))
                    .thenThrow(AuthException.forbidden("Not allowed"));
        })) {
            MaterialDownloadServlet download = new MaterialDownloadServlet();
            ServletConfig cfg = mock(ServletConfig.class);
            ServletContext ctx = com.eduvault.testutil.ServletMocks.servletContext();
            when(cfg.getServletContext()).thenReturn(ctx);
            download.init(cfg);

            RequestMock okReq = new RequestMock("GET", "/materials/download", null, sess).withParam("id", "1");
            ResponseMock okRes = new ResponseMock();
            download.service(okReq.request, okRes.response);
            assertEquals("application/pdf", okRes.contentType.get());
            assertEquals("nosniff", okRes.headers.get("X-Content-Type-Options"));
            assertEquals("attachment; filename=\"notes.pdf\"", okRes.headers.get("Content-Disposition"));
            assertArrayEquals(bytes, okRes.binaryBody.toByteArray());

            RequestMock deniedReq = new RequestMock("GET", "/materials/download", null, sess).withParam("id", "99");
            ResponseMock deniedRes = new ResponseMock();
            download.service(deniedReq.request, deniedRes.response);
            assertEquals(403, deniedRes.status.get());
            assertEquals("/WEB-INF/views/forbidden.jsp", deniedReq.forwardedTo.get());
        }
    }

    @Test
    void reportReviewAndMyMaterialsServletsRouteAndRedirectSafely() throws Exception {
        SessionMock sess = new SessionMock();
        sess.attrs.put("userId", 5);

        try (MockedConstruction<MaterialService> matSvc = mockConstruction(MaterialService.class, (svc, ctx) -> {
            when(svc.mySubmissions(5)).thenReturn(List.of());
            when(svc.searchApproved(any())).thenReturn(List.of());
            when(svc.reviewOverview(eq(5), any())).thenReturn(Map.of());
        })) {
            MyMaterialsServlet mine = new MyMaterialsServlet();
            RequestMock mineReq = new RequestMock("GET", "/materials/mine", null, sess);
            mine.service(mineReq.request, new ResponseMock().response);
            assertEquals("/WEB-INF/views/materials-mine.jsp", mineReq.forwardedTo.get());

            MaterialReportServlet report = new MaterialReportServlet();
            RequestMock repPostCourse = new RequestMock("POST", "/materials/report", null, sess)
                    .withParam("materialId", "7").withParam("reason", "Broken file link")
                    .withParam("returnTo", "course").withParam("courseId", "15");
            ResponseMock repRes = new ResponseMock();
            report.service(repPostCourse.request, repRes.response);
            assertEquals("/eduvault/student/course?id=15&reported=1", repRes.redirectedTo.get());

            MaterialsReviewServlet review = new MaterialsReviewServlet();
            RequestMock revPost = new RequestMock("POST", "/materials/review", null, sess)
                    .withParam("action", "approve").withParam("materialId", "7");
            ResponseMock revRes = new ResponseMock();
            review.service(revPost.request, revRes.response);
            assertEquals("/eduvault/materials/review?saved=1", revRes.redirectedTo.get());
        }
    }
}
