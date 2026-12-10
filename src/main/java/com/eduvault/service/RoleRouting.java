package com.eduvault.service;

import com.eduvault.model.Assignment;
import com.eduvault.model.Role;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Pure post-login and active-role resolution rules.
 * Priority order when no valid remembered role exists:
 * student > department dean > instructor > college admin > system admin.
 */
public final class RoleRouting {
    public static final List<Role> PRIORITY_ORDER = List.of(
            Role.STUDENT,
            Role.DEPARTMENT_DEAN,
            Role.INSTRUCTOR,
            Role.COLLEGE_ADMIN,
            Role.SYSTEM_ADMIN
    );

    private RoleRouting() {
    }

    /** Returns distinct held roles ordered by priority. */
    public static List<Role> orderedRoles(List<Assignment> assignments) {
        if (assignments == null || assignments.isEmpty()) {
            return List.of();
        }
        Set<Role> heldSet = new LinkedHashSet<>();
        for (Assignment a : assignments) {
            if (a != null && a.role() != null && a.scope() != null && a.scope().id() >= 0) {
                heldSet.add(a.role());
            }
        }
        List<Role> ordered = new ArrayList<>();
        for (Role r : PRIORITY_ORDER) {
            if (heldSet.contains(r)) {
                ordered.add(r);
            }
        }
        for (Role r : heldSet) {
            if (!ordered.contains(r)) {
                ordered.add(r);
            }
        }
        return List.copyOf(ordered);
    }

    public static boolean hasStaffRole(List<Role> held) {
        return held != null && held.stream().anyMatch(Role::isStaff);
    }

    public static Optional<Role> resolveActiveRole(List<Role> held, Role sessionRole, Role persistedLastRole) {
        if (held == null || held.isEmpty()) {
            return Optional.empty();
        }
        if (sessionRole != null && held.contains(sessionRole)) {
            return Optional.of(sessionRole);
        }
        if (persistedLastRole != null && held.contains(persistedLastRole)) {
            return Optional.of(persistedLastRole);
        }
        for (Role r : PRIORITY_ORDER) {
            if (held.contains(r)) {
                return Optional.of(r);
            }
        }
        return Optional.of(held.get(0));
    }

    public static Optional<Role> resolveStaffRole(List<Role> held, Role sessionRole, Role persistedLastRole) {
        if (held == null || held.isEmpty()) {
            return Optional.empty();
        }
        List<Role> staff = held.stream().filter(Role::isStaff).toList();
        return resolveActiveRole(
                staff,
                sessionRole != null && sessionRole.isStaff() ? sessionRole : null,
                persistedLastRole != null && persistedLastRole.isStaff() ? persistedLastRole : null
        );
    }

    /** Concrete web destination for a role (never returns /home). */
    public static String targetPath(Role role) {
        if (role == null) {
            throw new IllegalArgumentException("Role is required");
        }
        return role == Role.STUDENT ? "/student" : "/staff";
    }
}
