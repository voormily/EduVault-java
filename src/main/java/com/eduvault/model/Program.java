package com.eduvault.model;

public record Program(int id, String name, int departmentId, int collegeId) {
    // JSP's expression language needs getter-style names
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
