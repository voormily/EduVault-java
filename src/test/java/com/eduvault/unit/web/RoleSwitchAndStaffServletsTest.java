package com.eduvault.unit.web;

import com.eduvault.model.Assignment;
import com.eduvault.model.Role;
import com.eduvault.model.Scope;
import com.eduvault.model.User;
import com.eduvault.service.RoleService;
import com.eduvault.service.StaffStatsService;
import com.eduvault.testutil.ServletMocks.RequestMock;
import com.eduvault.testutil.ServletMocks.ResponseMock;
import com.eduvault.testutil.ServletMocks.SessionMock;
import com.eduvault.web.RoleSwitchServlet;
import com.eduvault.web.StaffStatsServlet;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class RoleSwitchAndStaffServletsTest {

    @Test
    void roleSwitchValidatesHeldRolePersistsLastRoleAndRejectsUnauthorizedRole() throws Exception {
        User user = new User(7, "dual@edu.local", "Dual Role", "hash", true, true);
        List<Assignment> assignments = List.of(
                new Assignment(1, 7, Role.STUDENT, new Scope(2, 2, 1, "SE")),
                new Assignment(2, 7, Role.INSTRUCTOR, new Scope(15, 2, 1, "SE301 Section A"))
        );

        try (MockedConstruction<RoleService> mocked = mockConstruction(RoleService.class, (svc, ctx) ->
                when(svc.current(7)).thenReturn(Optional.of(new RoleService.Current(user, assignments))))) {

            RoleSwitchServlet servlet = new RoleSwitchServlet();
            SessionMock sess = new SessionMock();
            sess.attrs.put("userId", 7);

            RequestMock toInstructor = new RequestMock("POST", "/role/switch", null, sess).withParam("role", "instructor");
            ResponseMock res1 = new ResponseMock();
            servlet.service(toInstructor.request, res1.response);
            assertEquals("/eduvault/staff", res1.redirectedTo.get());
            assertEquals("instructor", sess.attrs.get("activeRole"));
            verify(mocked.constructed().get(0)).saveLastRole(7, Role.INSTRUCTOR);

            RequestMock toStudent = new RequestMock("POST", "/role/switch", null, sess).withParam("role", "student");
            ResponseMock res2 = new ResponseMock();
            servlet.service(toStudent.request, res2.response);
            assertEquals("/eduvault/student", res2.redirectedTo.get());
            assertEquals("student", sess.attrs.get("activeRole"));
            verify(mocked.constructed().get(0)).saveLastRole(7, Role.STUDENT);

            RequestMock forbiddenSwitch = new RequestMock("POST", "/role/switch", null, sess).withParam("role", "system_admin");
            ResponseMock res3 = new ResponseMock();
            servlet.service(forbiddenSwitch.request, res3.response);
            assertEquals(403, res3.status.get());
            assertEquals("/WEB-INF/views/forbidden.jsp", forbiddenSwitch.forwardedTo.get());
            assertEquals("student", sess.attrs.get("activeRole"));
        }
    }

    @Test
    void staffStatsServletServesStaffOverviewAndBlocksStudentOnlyUser() throws Exception {
        User stuOnly = new User(8, "stu@edu.local", "Student Only", "hash", true, true);
        User dean = new User(9, "dean@edu.local", "SE Dean", "hash", true, true);
        List<Assignment> stuRoles = List.of(new Assignment(1, 8, Role.STUDENT, new Scope(2, 2, 1, "SE")));
        List<Assignment> deanRoles = List.of(new Assignment(2, 9, Role.DEPARTMENT_DEAN, new Scope(2, 2, 1, "SE")));

        StaffStatsService.StaffOverview fakeOverview = new StaffStatsService.StaffOverview(
                Role.DEPARTMENT_DEAN,
                "SE",
                List.of(new StaffStatsService.StatCard("Pending Reviews", 3, "In scope", "hourglass_top")),
                "Department Courses Summary",
                List.of("Code", "Course Title"),
                List.of()
        );

        try (MockedConstruction<RoleService> rlMock = mockConstruction(RoleService.class, (svc, ctx) -> {
            when(svc.current(8)).thenReturn(Optional.of(new RoleService.Current(stuOnly, stuRoles)));
            when(svc.current(9)).thenReturn(Optional.of(new RoleService.Current(dean, deanRoles)));
        });
             MockedConstruction<StaffStatsService> stMock = mockConstruction(StaffStatsService.class, (svc, ctx) ->
                     when(svc.loadOverview(eq(Role.DEPARTMENT_DEAN), any())).thenReturn(fakeOverview))) {

            StaffStatsServlet servlet = new StaffStatsServlet();

            SessionMock stuSess = new SessionMock();
            stuSess.attrs.put("userId", 8);
            RequestMock stuReq = new RequestMock("GET", "/staff", null, stuSess);
            ResponseMock stuRes = new ResponseMock();
            servlet.service(stuReq.request, stuRes.response);
            assertEquals(403, stuRes.status.get());
            assertEquals("/WEB-INF/views/forbidden.jsp", stuReq.forwardedTo.get());

            SessionMock deanSess = new SessionMock();
            deanSess.attrs.put("userId", 9);
            RequestMock deanReq = new RequestMock("GET", "/staff", null, deanSess);
            ResponseMock deanRes = new ResponseMock();
            servlet.service(deanReq.request, deanRes.response);
            assertEquals(200, deanRes.status.get());
            assertEquals("/WEB-INF/views/staff-stats.jsp", deanReq.forwardedTo.get());
            assertSame(fakeOverview, deanReq.attrs.get("overview"));
        }
    }
}
