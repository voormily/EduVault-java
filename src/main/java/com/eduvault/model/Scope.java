package com.eduvault.model;

/** Where a role applies. Unused ids are 0 (all are 0 for the platform). */
public record Scope(int id, int departmentId, int collegeId, String name) {
    public static final Scope PLATFORM = new Scope(0, 0, 0, "Whole platform");
}
