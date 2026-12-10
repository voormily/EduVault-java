package com.eduvault.unit.service;

import com.eduvault.model.Assignment;
import com.eduvault.model.Role;
import com.eduvault.model.Scope;
import com.eduvault.service.RoleRouting;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class RoleRoutingTest {

    private static Assignment a(Role role, int scopeId) {
        return new Assignment(1, 10, role, new Scope(scopeId, 1, 1, role.getLabel()));
    }

    @Test
    void enforcesFallbackPriorityOrderAndOrdersDistinctRoles() {
        List<Assignment> allStaff = List.of(
                a(Role.SYSTEM_ADMIN, 0),
                a(Role.COLLEGE_ADMIN, 1),
                a(Role.INSTRUCTOR, 10),
                a(Role.DEPARTMENT_DEAN, 2)
        );
        assertEquals(
                List.of(Role.DEPARTMENT_DEAN, Role.INSTRUCTOR, Role.COLLEGE_ADMIN, Role.SYSTEM_ADMIN),
                RoleRouting.orderedRoles(allStaff)
        );
        assertEquals(Role.DEPARTMENT_DEAN,
                RoleRouting.resolveActiveRole(RoleRouting.orderedRoles(allStaff), null, null).orElseThrow());

        List<Role> stuAndDean = RoleRouting.orderedRoles(List.of(a(Role.DEPARTMENT_DEAN, 2), a(Role.STUDENT, 2)));
        assertEquals(Role.STUDENT, RoleRouting.resolveActiveRole(stuAndDean, null, null).orElseThrow());

        List<Role> insAndCol = RoleRouting.orderedRoles(List.of(a(Role.COLLEGE_ADMIN, 1), a(Role.INSTRUCTOR, 10)));
        assertEquals(Role.INSTRUCTOR, RoleRouting.resolveActiveRole(insAndCol, null, null).orElseThrow());

        List<Role> colAndSys = RoleRouting.orderedRoles(List.of(a(Role.SYSTEM_ADMIN, 0), a(Role.COLLEGE_ADMIN, 1)));
        assertEquals(Role.COLLEGE_ADMIN, RoleRouting.resolveActiveRole(colAndSys, null, null).orElseThrow());
    }

    @Test
    void respectsRememberedRoleWhenHeldAndIgnoresStaleOrEmptyRoles() {
        List<Role> held = List.of(Role.STUDENT, Role.INSTRUCTOR);

        assertEquals(Role.INSTRUCTOR,
                RoleRouting.resolveActiveRole(held, null, Role.INSTRUCTOR).orElseThrow());
        assertEquals(Role.STUDENT,
                RoleRouting.resolveActiveRole(held, Role.STUDENT, Role.INSTRUCTOR).orElseThrow());
        assertEquals(Role.STUDENT,
                RoleRouting.resolveActiveRole(held, Role.DEPARTMENT_DEAN, Role.SYSTEM_ADMIN).orElseThrow());

        assertEquals(Optional.empty(), RoleRouting.resolveActiveRole(List.of(), Role.STUDENT, Role.STUDENT));
        assertEquals("/student", RoleRouting.targetPath(Role.STUDENT));
        assertEquals("/staff", RoleRouting.targetPath(Role.INSTRUCTOR));
        assertEquals("/staff", RoleRouting.targetPath(Role.DEPARTMENT_DEAN));
        assertEquals("/staff", RoleRouting.targetPath(Role.COLLEGE_ADMIN));
        assertEquals("/staff", RoleRouting.targetPath(Role.SYSTEM_ADMIN));
    }
}
