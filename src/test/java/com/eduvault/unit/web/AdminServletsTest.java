package com.eduvault.unit.web;

import com.eduvault.service.AuthException;
import com.eduvault.service.CatalogService;
import com.eduvault.service.RoleService;
import com.eduvault.service.StructureService;
import com.eduvault.testutil.ServletMocks.RequestMock;
import com.eduvault.testutil.ServletMocks.ResponseMock;
import com.eduvault.testutil.ServletMocks.SessionMock;
import com.eduvault.util.Db;
import com.eduvault.web.CoursesServlet;
import com.eduvault.web.HealthServlet;
import com.eduvault.web.RolesServlet;
import com.eduvault.web.StructureServlet;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AdminServletsTest {

    @Test
    void coursesServletHandlesGetAndAllPostActions() throws Exception {
        SessionMock sess = new SessionMock();
        sess.attrs.put("userId", 1);

        try (MockedConstruction<CatalogService> cat = mockConstruction(CatalogService.class, (svc, ctx) -> {
            when(svc.overview(any(), any(), any())).thenReturn(Map.of("canWrite", true));
            doThrow(new AuthException("Invalid course", 400))
                    .when(svc).addCourse(eq(1), any(), eq("1"), eq(""), any(), any(), any());
        })) {
            CoursesServlet servlet = new CoursesServlet();

            RequestMock getReq = new RequestMock("GET", "/courses", null, sess)
                    .withParam("q", "SE").withParam("programId", "1");
            servlet.service(getReq.request, new ResponseMock().response);
            assertEquals("/WEB-INF/views/courses.jsp", getReq.forwardedTo.get());

            for (String action : List.of("term", "course", "courseActive", "place",
                    "offering", "offeringStatus", "assignInstructor", "revokeInstructor")) {
                RequestMock postReq = new RequestMock("POST", "/courses", null, sess)
                        .withParam("action", action)
                        .withParam("departmentId", "1")
                        .withParam("code", "SE999")
                        .withParam("title", "Test Course")
                        .withParam("credits", "3");
                ResponseMock postRes = new ResponseMock();
                servlet.service(postReq.request, postRes.response);
                assertEquals("/eduvault/courses?saved=1", postRes.redirectedTo.get());
            }

            RequestMock errReq = new RequestMock("POST", "/courses", null, sess)
                    .withParam("action", "course").withParam("departmentId", "1").withParam("code", "");
            ResponseMock errRes = new ResponseMock();
            servlet.service(errReq.request, errRes.response);
            assertEquals(400, errRes.status.get());
            assertEquals("Invalid course", errReq.attrs.get("error"));

            RequestMock unknownReq = new RequestMock("POST", "/courses", null, sess).withParam("action", "bogus");
            ResponseMock unknownRes = new ResponseMock();
            servlet.service(unknownReq.request, unknownRes.response);
            assertEquals(400, unknownRes.status.get());
        }
    }

    @Test
    void structureAndRolesServletsHandleGetPostAndValidationErrors() throws Exception {
        SessionMock sess = new SessionMock();
        sess.attrs.put("userId", 1);

        try (MockedConstruction<StructureService> st = mockConstruction(StructureService.class, (svc, ctx) -> {
            when(svc.overview(any())).thenReturn(Map.of("colleges", List.of()));
            doThrow(new AuthException("Duplicate code")).when(svc).addCollege(eq(1), any(), eq("COT"), eq("COT"));
        });
             MockedConstruction<RoleService> rl = mockConstruction(RoleService.class, (svc, ctx) -> {
                 when(svc.lookup(1, "user@edu.local"))
                         .thenReturn(new RoleService.Lookup("user@edu.local", "User", List.of(), List.of(), List.of()));
                 doThrow(new AuthException("Cannot revoke")).when(svc).revoke(1, "99");
             })) {
            StructureServlet structure = new StructureServlet();
            for (String action : List.of("college", "department", "program")) {
                RequestMock req = new RequestMock("POST", "/structure", null, sess)
                        .withParam("action", action).withParam("name", "Engineering").withParam("code", "ENG");
                ResponseMock res = new ResponseMock();
                structure.service(req.request, res.response);
                assertEquals("/eduvault/structure?saved=1", res.redirectedTo.get());
            }

            RequestMock badCol = new RequestMock("POST", "/structure", null, sess)
                    .withParam("action", "college").withParam("name", "COT").withParam("code", "COT");
            badCol.attrs.put("assignments", List.of());
            structure.service(badCol.request, new ResponseMock().response);
            assertEquals("Duplicate code", badCol.attrs.get("error"));

            RolesServlet roles = new RolesServlet();
            RequestMock getLookup = new RequestMock("GET", "/roles", null, sess).withParam("email", "user@edu.local");
            roles.service(getLookup.request, new ResponseMock().response);
            assertNotNull(getLookup.attrs.get("found"));
            assertEquals("/WEB-INF/views/roles.jsp", getLookup.forwardedTo.get());

            RequestMock grantOk = new RequestMock("POST", "/roles", null, sess)
                    .withParam("action", "grant").withParam("email", "user@edu.local").withParam("choice", "SYSTEM_ADMIN");
            roles.service(grantOk.request, new ResponseMock().response);
            assertEquals("Role granted.", grantOk.attrs.get("notice"));

            RequestMock revFail = new RequestMock("POST", "/roles", null, sess)
                    .withParam("action", "revoke").withParam("assignmentId", "99");
            roles.service(revFail.request, new ResponseMock().response);
            assertEquals("Cannot revoke", revFail.attrs.get("error"));
        }
    }

    @Test
    void healthServletReports200WhenDbReachableAnd500WhenDbFails() throws Exception {
        Connection okConn = mock(Connection.class);
        Statement st = mock(Statement.class);
        ResultSet rs = mock(ResultSet.class);
        when(okConn.createStatement()).thenReturn(st);
        when(st.executeQuery(anyString())).thenReturn(rs);
        when(rs.getInt(1)).thenReturn(26);

        try (MockedStatic<Db> db = mockStatic(Db.class)) {
            db.when(Db::getConnection).thenReturn(okConn).thenThrow(new SQLException("DB down"));
            HealthServlet health = new HealthServlet();
            ServletConfig cfg = mock(ServletConfig.class);
            ServletContext sc = com.eduvault.testutil.ServletMocks.servletContext();
            when(cfg.getServletContext()).thenReturn(sc);
            health.init(cfg);

            ResponseMock r1 = new ResponseMock();
            health.service(new RequestMock("GET", "/health", null, null).request, r1.response);
            assertEquals(200, r1.status.get());
            assertTrue(r1.textBody.toString().contains("Tables: 26"));

            ResponseMock r2 = new ResponseMock();
            health.service(new RequestMock("GET", "/health", null, null).request, r2.response);
            assertEquals(500, r2.status.get());
        }
    }
}
