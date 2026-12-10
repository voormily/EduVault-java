package com.eduvault.unit.web;

import com.eduvault.model.Assignment;
import com.eduvault.model.Role;
import com.eduvault.model.Scope;
import com.eduvault.model.User;
import com.eduvault.service.RoleService;
import com.eduvault.testutil.ServletMocks.RequestMock;
import com.eduvault.testutil.ServletMocks.ResponseMock;
import com.eduvault.testutil.ServletMocks.SessionMock;
import com.eduvault.web.AccessFilter;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests AccessFilter authentication, session invalidation, and server-side RBAC on every protected route.
 */
class AccessFilterTest {

    @Test
    void unauthenticatedOrDeactivatedUserSessionIsInvalidatedAndRedirectedToLogin() throws Exception {
        try (MockedConstruction<RoleService> mocked = mockConstruction(RoleService.class, (svc, ctx) -> {
            when(svc.current(99)).thenReturn(Optional.empty());
        })) {
            AccessFilter filter = new AccessFilter();
            SessionMock anonSess = new SessionMock();
            RequestMock anonReq = new RequestMock("GET", "/student", null, anonSess);
            ResponseMock anonRes = new ResponseMock();
            FilterChain chain = mock(FilterChain.class);

            filter.doFilter(anonReq.request, anonRes.response, chain);
            assertTrue(anonSess.invalidated);
            assertEquals("/eduvault/login", anonRes.redirectedTo.get());

            SessionMock deactivatedSess = new SessionMock();
            deactivatedSess.attrs.put("userId", 99);
            RequestMock deactivatedReq = new RequestMock("GET", "/home", null, deactivatedSess);
            ResponseMock deactivatedRes = new ResponseMock();
            filter.doFilter(deactivatedReq.request, deactivatedRes.response, chain);
            assertTrue(deactivatedSess.invalidated);
            assertEquals("/eduvault/login", deactivatedRes.redirectedTo.get());
            verify(chain, never()).doFilter(anonReq.request, anonRes.response);
        }
    }

    @Test
    void enforcesRoleBasedAccessAcrossAreasStructureRolesCoursesAndReview() throws Exception {
        User activeUser = new User(5, "u@edu.local", "Test User", "hash", true, true);
        Assignment studentRole = new Assignment(1, 5, Role.STUDENT, new Scope(2, 2, 1, "SE"));
        Assignment deanRole = new Assignment(2, 5, Role.DEPARTMENT_DEAN, new Scope(2, 2, 1, "SE"));

        try (MockedConstruction<RoleService> mocked = mockConstruction(RoleService.class, (svc, ctx) -> {
            when(svc.current(5)).thenReturn(Optional.of(new RoleService.Current(activeUser, List.of(studentRole))));
            when(svc.current(6)).thenReturn(Optional.of(new RoleService.Current(activeUser, List.of(deanRole))));
            when(svc.current(7)).thenReturn(Optional.of(new RoleService.Current(activeUser, List.of())));
        })) {
            AccessFilter filter = new AccessFilter();
            FilterChain chain = mock(FilterChain.class);

            SessionMock stuSess = new SessionMock();
            stuSess.attrs.put("userId", 5);

            ResponseMock okStudent = runFilter(filter, "GET", "/student", stuSess, chain);
            assertEquals(200, okStudent.status.get());

            ResponseMock okCourseRead = runFilter(filter, "GET", "/courses", stuSess, chain);
            assertEquals(200, okCourseRead.status.get());

            for (String path : List.of("/staff", "/instructor", "/dean", "/college", "/admin", "/roles", "/structure", "/materials/review")) {
                ResponseMock denied = runFilter(filter, "GET", path, stuSess, chain);
                assertEquals(403, denied.status.get(), "Expected 403 for student on " + path);
            }
            ResponseMock deniedCoursePost = runFilter(filter, "POST", "/courses", stuSess, chain);
            assertEquals(403, deniedCoursePost.status.get());

            SessionMock deanSess = new SessionMock();
            deanSess.attrs.put("userId", 6);
            deanSess.attrs.put("activeRole", "instructor"); // stale session role falls back to held dean role

            assertEquals(200, runFilter(filter, "GET", "/staff", deanSess, chain).status.get());
            assertEquals("department_dean", deanSess.attrs.get("activeRole"));
            assertEquals(200, runFilter(filter, "GET", "/dean", deanSess, chain).status.get());
            assertEquals(200, runFilter(filter, "POST", "/courses", deanSess, chain).status.get());
            assertEquals(200, runFilter(filter, "GET", "/materials/review", deanSess, chain).status.get());
            assertEquals(403, runFilter(filter, "GET", "/student", deanSess, chain).status.get());
            assertEquals(403, runFilter(filter, "GET", "/structure", deanSess, chain).status.get());

            SessionMock zeroRoleSess = new SessionMock();
            zeroRoleSess.attrs.put("userId", 7);
            RequestMock zeroReq = new RequestMock("GET", "/home", null, zeroRoleSess);
            ResponseMock zeroRes = new ResponseMock();
            filter.doFilter(zeroReq.request, zeroRes.response, chain);
            assertEquals(403, zeroRes.status.get());
            assertEquals(Boolean.TRUE, zeroReq.attrs.get("noRoles"));
            assertEquals("/WEB-INF/views/forbidden.jsp", zeroReq.forwardedTo.get());
        }
    }

    private static ResponseMock runFilter(AccessFilter filter, String method, String path,
                                          SessionMock sess, FilterChain chain) throws Exception {
        RequestMock req = new RequestMock(method, path, null, sess);
        ResponseMock res = new ResponseMock();
        filter.doFilter(req.request, res.response, chain);
        return res;
    }
}
