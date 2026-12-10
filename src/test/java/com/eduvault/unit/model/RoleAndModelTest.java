package com.eduvault.unit.model;

import com.eduvault.model.Assignment;
import com.eduvault.model.Option;
import com.eduvault.model.Program;
import com.eduvault.model.Role;
import com.eduvault.model.Scope;
import com.eduvault.model.User;
import com.eduvault.service.AuthException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoleAndModelTest {

    @Test
    void roleEnumMapsCodesLabelsScopesAndAreas() {
        assertEquals(Role.STUDENT, Role.fromCode("student"));
        assertEquals("/student", Role.STUDENT.getArea());
        assertEquals("department", Role.STUDENT.scopeType());

        assertEquals(Role.INSTRUCTOR, Role.fromCode("instructor"));
        assertEquals("offering", Role.INSTRUCTOR.scopeType());

        assertEquals(Role.DEPARTMENT_DEAN, Role.fromCode("department_dean"));
        assertEquals("/dean", Role.DEPARTMENT_DEAN.getArea());

        assertEquals(Role.COLLEGE_ADMIN, Role.fromCode("college_admin"));
        assertEquals("/college", Role.COLLEGE_ADMIN.getArea());

        assertEquals(Role.SYSTEM_ADMIN, Role.fromCode("system_admin"));
        assertEquals("platform", Role.SYSTEM_ADMIN.scopeType());

        assertThrows(IllegalArgumentException.class, () -> Role.fromCode("unknown_role"));
    }

    @Test
    void modelsAndAuthExceptionExposeExpectedProperties() {
        Scope dept = new Scope(12, 12, 3, "Software Engineering");
        Assignment a = new Assignment(7, 55, Role.DEPARTMENT_DEAN, dept);
        assertEquals(7, a.getId());
        assertEquals("Department Dean - Software Engineering", a.getDescription());
        assertEquals(0, Scope.PLATFORM.id());

        Program p = new Program(1, "BSc Software Engineering", 12, 3);
        assertEquals(1, p.getId());
        assertEquals("BSc Software Engineering", p.getName());

        Option opt = new Option("instructor:5", "Instructor - SE101");
        assertEquals("instructor:5", opt.getValue());
        assertEquals("Instructor - SE101", opt.getText());

        User u = new User(10, "a@b.edu", "Test User", "hash", true, true);
        assertTrue(u.active());
        assertTrue(u.emailVerified());

        AuthException badReq = new AuthException("Bad input");
        assertEquals(400, badReq.status());

        AuthException forbidden = AuthException.forbidden("Denied");
        assertEquals(403, forbidden.status());
        assertEquals("Denied", forbidden.getMessage());
    }
}
