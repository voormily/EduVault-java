package com.eduvault.unit.service;

import com.eduvault.model.Assignment;
import com.eduvault.model.Role;
import com.eduvault.model.Scope;
import com.eduvault.service.Policy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Exhaustive unit verification of Policy RBAC grant and revoke rules. */
class PolicyTest {

    private static final Scope PLATFORM = Scope.PLATFORM;
    private static final Scope COL_1 = new Scope(1, 0, 1, "College 1");
    private static final Scope COL_2 = new Scope(2, 0, 2, "College 2");
    private static final Scope DEPT_10 = new Scope(10, 10, 1, "SE Dept");
    private static final Scope DEPT_20 = new Scope(20, 20, 2, "Math Dept");
    private static final Scope OFF_100 = new Scope(100, 10, 1, "SE101 Sec A");
    private static final Scope OFF_200 = new Scope(200, 20, 2, "MATH101 Sec A");

    @Test
    void nobodyCanChangeOwnRolesOrGrantStudentRole() {
        List<Assignment> sysAdmin = List.of(new Assignment(1, 1, Role.SYSTEM_ADMIN, PLATFORM));

        assertFalse(Policy.canGrant(1, sysAdmin, 1, Role.SYSTEM_ADMIN, PLATFORM));
        assertFalse(Policy.canGrant(1, sysAdmin, 2, Role.STUDENT, DEPT_10));

        Assignment ownRole = new Assignment(2, 1, Role.SYSTEM_ADMIN, PLATFORM);
        assertFalse(Policy.canRevoke(1, sysAdmin, ownRole, 2));
    }

    @Test
    void systemAdminCanManageAllNonStudentRolesAcrossScopes() {
        List<Assignment> sys = List.of(new Assignment(1, 1, Role.SYSTEM_ADMIN, PLATFORM));

        assertTrue(Policy.canGrant(1, sys, 2, Role.SYSTEM_ADMIN, PLATFORM));
        assertTrue(Policy.canGrant(1, sys, 2, Role.COLLEGE_ADMIN, COL_2));
        assertTrue(Policy.canGrant(1, sys, 2, Role.DEPARTMENT_DEAN, DEPT_20));
        assertTrue(Policy.canGrant(1, sys, 2, Role.INSTRUCTOR, OFF_200));
    }

    @Test
    void collegeAdminCanManageDeansAndInstructorsOnlyWithinOwnCollege() {
        List<Assignment> colAdmin = List.of(new Assignment(1, 10, Role.COLLEGE_ADMIN, COL_1));

        assertFalse(Policy.canGrant(10, colAdmin, 20, Role.SYSTEM_ADMIN, PLATFORM));
        assertFalse(Policy.canGrant(10, colAdmin, 20, Role.COLLEGE_ADMIN, COL_1));
        assertTrue(Policy.canGrant(10, colAdmin, 20, Role.DEPARTMENT_DEAN, DEPT_10));
        assertTrue(Policy.canGrant(10, colAdmin, 20, Role.INSTRUCTOR, OFF_100));

        assertFalse(Policy.canGrant(10, colAdmin, 20, Role.DEPARTMENT_DEAN, DEPT_20));
        assertFalse(Policy.canGrant(10, colAdmin, 20, Role.INSTRUCTOR, OFF_200));
    }

    @Test
    void deanCanGrantInstructorOnlyInOwnDepartmentAndLowerRolesCannotGrantAnything() {
        List<Assignment> dean = List.of(new Assignment(1, 30, Role.DEPARTMENT_DEAN, DEPT_10));
        List<Assignment> instructor = List.of(new Assignment(2, 40, Role.INSTRUCTOR, OFF_100));
        List<Assignment> student = List.of(new Assignment(3, 50, Role.STUDENT, DEPT_10));

        assertTrue(Policy.canGrant(30, dean, 50, Role.INSTRUCTOR, OFF_100));
        assertFalse(Policy.canGrant(30, dean, 50, Role.INSTRUCTOR, OFF_200));
        assertFalse(Policy.canGrant(30, dean, 50, Role.DEPARTMENT_DEAN, DEPT_10));

        assertFalse(Policy.canGrant(40, instructor, 50, Role.INSTRUCTOR, OFF_100));
        assertFalse(Policy.canGrant(50, student, 60, Role.INSTRUCTOR, OFF_100));
    }

    @Test
    void revokeProtectsLastSystemAdminAndEnforcesStudentRevokeHierarchy() {
        List<Assignment> sys = List.of(new Assignment(1, 1, Role.SYSTEM_ADMIN, PLATFORM));
        List<Assignment> colAdmin = List.of(new Assignment(2, 10, Role.COLLEGE_ADMIN, COL_1));
        List<Assignment> dean = List.of(new Assignment(3, 30, Role.DEPARTMENT_DEAN, DEPT_10));
        List<Assignment> otherDean = List.of(new Assignment(4, 31, Role.DEPARTMENT_DEAN, DEPT_20));

        Assignment otherSysAdmin = new Assignment(10, 2, Role.SYSTEM_ADMIN, PLATFORM);
        assertFalse(Policy.canRevoke(1, sys, otherSysAdmin, 1), "Cannot revoke last system admin");
        assertTrue(Policy.canRevoke(1, sys, otherSysAdmin, 2));

        Assignment studentAssignment = new Assignment(11, 50, Role.STUDENT, DEPT_10);
        assertTrue(Policy.canRevoke(1, sys, studentAssignment, 1));
        assertTrue(Policy.canRevoke(10, colAdmin, studentAssignment, 1));
        assertTrue(Policy.canRevoke(30, dean, studentAssignment, 1));
        assertFalse(Policy.canRevoke(31, otherDean, studentAssignment, 1));
    }
}
