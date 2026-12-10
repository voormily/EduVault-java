package com.eduvault.service;

import com.eduvault.dao.RoleDao;
import com.eduvault.dao.UserDao;
import com.eduvault.model.Assignment;
import com.eduvault.model.Option;
import com.eduvault.model.Role;
import com.eduvault.model.Scope;
import com.eduvault.model.User;
import com.eduvault.util.Db;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RoleService {
    private final UserDao users = new UserDao();
    private final RoleDao roles = new RoleDao();

    /** The signed-in user with current roles; empty if the account is gone or deactivated. */
    public Optional<Current> current(int userId) throws SQLException {
        try (Connection c = Db.getConnection()) {
            Optional<User> user = users.findById(c, userId).filter(User::active);
            if (user.isEmpty()) {
                return Optional.empty();
            }
            return Optional.of(new Current(user.get(), roles.activeFor(c, userId)));
        }
    }

    public Optional<Role> lastRole(int userId) throws SQLException {
        try (Connection c = Db.getConnection()) {
            return users.findLastRole(c, userId);
        }
    }

    public void saveLastRole(int userId, Role role) throws SQLException {
        try (Connection c = Db.getConnection()) {
            users.updateLastRole(c, userId, role);
        }
    }

    public record Current(User user, List<Assignment> assignments) {
    }

    /** What the actor may see and do for the account with this email. */
    public Lookup lookup(int actorId, String email) throws SQLException {
        try (Connection c = Db.getConnection()) {
            User target = target(c, email);
            List<Assignment> actor = roles.activeFor(c, actorId);
            List<Assignment> held = roles.activeFor(c, target.id());
            int admins = roles.lockSystemAdmins(c);
            List<Integer> revocable = held.stream()
                    .filter(a -> Policy.canRevoke(actorId, actor, a, admins))
                    .map(Assignment::id)
                    .toList();
            List<Option> options = new ArrayList<>();
            for (Role role : Role.values()) {
                for (Scope scope : roles.scopes(c, role).values()) {
                    if (Policy.canGrant(actorId, actor, target.id(), role, scope)) {
                        options.add(new Option(role.code() + ":" + scope.id(),
                                role.getLabel() + " - " + scope.name()));
                    }
                }
            }
            return new Lookup(target.email(), target.fullName(), held, revocable, options);
        }
    }

    public record Lookup(String email, String name, List<Assignment> held,
                         List<Integer> revocable, List<Option> options) {
        public String getEmail() {
            return email;
        }

        public String getName() {
            return name;
        }

        public List<Assignment> getHeld() {
            return held;
        }

        public List<Integer> getRevocable() {
            return revocable;
        }

        public List<Option> getOptions() {
            return options;
        }
    }

    /** choice has the form "role_code:scopeId". */
    public void grant(int actorId, String email, String choice) throws SQLException {
        Role role;
        int scopeId;
        try {
            String[] parts = choice.split(":");
            role = Role.fromCode(parts[0]);
            scopeId = Integer.parseInt(parts[1]);
        } catch (RuntimeException e) {
            throw new AuthException("Choose a role.");
        }
        try (Connection c = Db.getConnection()) {
            c.setAutoCommit(false);
            try {
                User target = target(c, email);
                if (!target.active() || !target.emailVerified()) {
                    throw new AuthException("Only active, verified accounts can receive roles.");
                }
                Scope scope = roles.scopes(c, role).get(scopeId);
                if (scope == null || !Policy.canGrant(actorId, roles.activeFor(c, actorId), target.id(), role, scope)) {
                    throw new AuthException("You are not allowed to grant that role.");
                }
                // checked here too, because a NULL scope_id is easy to get wrong
                if (Policy.holds(roles.activeFor(c, target.id()), role, scope.id())) {
                    throw new AuthException("This user already has that role.");
                }
                roles.grant(c, target.id(), role, scope.id(), actorId);
                roles.log(c, actorId, "role.grant", target.id(), role.code() + " - " + scope.name());
                c.commit();
            } catch (SQLIntegrityConstraintViolationException e) {
                c.rollback();
                throw new AuthException("This user already has that role.");
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void revoke(int actorId, String assignmentId) throws SQLException {
        int id;
        try {
            id = Integer.parseInt(assignmentId);
        } catch (NumberFormatException e) {
            throw new AuthException("Role not found.");
        }
        try (Connection c = Db.getConnection()) {
            c.setAutoCommit(false);
            try {
                int admins = roles.lockSystemAdmins(c);
                Assignment target = roles.findActive(c, id);
                if (target == null || !Policy.canRevoke(actorId, roles.activeFor(c, actorId), target, admins)) {
                    throw new AuthException("You are not allowed to revoke that role.");
                }
                roles.revoke(c, id, actorId);
                roles.log(c, actorId, "role.revoke", target.userId(), target.getDescription());
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    private User target(Connection c, String email) throws SQLException {
        if (email == null || email.isBlank()) {
            throw new AuthException("Enter an email address.");
        }
        return users.findByEmail(c, email).orElseThrow(() -> new AuthException("No account with that email."));
    }
}
