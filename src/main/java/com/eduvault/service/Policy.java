package com.eduvault.service;

import com.eduvault.model.Assignment;
import com.eduvault.model.Role;
import com.eduvault.model.Scope;

import java.util.List;

/** The grant and revoke rules. No database code, so they are easy to read and test. */
public final class Policy {
    private Policy() {
    }

    public static boolean canGrant(int actorId, List<Assignment> actor, int targetId, Role role, Scope scope) {
        if (actorId == targetId) {
            return false; // nobody changes their own roles
        }
        boolean system = holds(actor, Role.SYSTEM_ADMIN, 0);
        boolean college = holds(actor, Role.COLLEGE_ADMIN, scope.collegeId());
        boolean dean = holds(actor, Role.DEPARTMENT_DEAN, scope.departmentId());
        return switch (role) {
            case STUDENT -> false; // only through self-registration
            case SYSTEM_ADMIN, COLLEGE_ADMIN -> system;
            case DEPARTMENT_DEAN -> system || college;
            case INSTRUCTOR -> system || college || dean;
        };
    }

    public static boolean canRevoke(int actorId, List<Assignment> actor, Assignment target, int systemAdmins) {
        if (actorId == target.userId()) {
            return false;
        }
        if (target.role() == Role.SYSTEM_ADMIN && systemAdmins <= 1) {
            return false;
        }
        if (target.role() == Role.STUDENT) {
            return holds(actor, Role.SYSTEM_ADMIN, 0)
                    || holds(actor, Role.COLLEGE_ADMIN, target.scope().collegeId())
                    || holds(actor, Role.DEPARTMENT_DEAN, target.scope().departmentId());
        }
        return canGrant(actorId, actor, target.userId(), target.role(), target.scope());
    }

    public static boolean holds(List<Assignment> assignments, Role role, int scopeId) {
        return assignments.stream().anyMatch(a -> a.role() == role && a.scope().id() == scopeId);
    }
}
