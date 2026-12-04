package com.eduvault.model;

/** An active role held by a user. */
public record Assignment(int id, int userId, Role role, Scope scope) {
    public int getId() {
        return id;
    }

    public String getDescription() {
        return role.getLabel() + " - " + scope.name();
    }
}
