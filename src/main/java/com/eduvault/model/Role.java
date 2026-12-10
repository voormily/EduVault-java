package com.eduvault.model;

public enum Role {
    STUDENT("student", "Student", "department", "/student"),
    INSTRUCTOR("instructor", "Instructor", "offering", "/instructor"),
    DEPARTMENT_DEAN("department_dean", "Department Dean", "department", "/dean"),
    COLLEGE_ADMIN("college_admin", "College Administrator", "college", "/college"),
    SYSTEM_ADMIN("system_admin", "System Administrator", "platform", "/admin");

    private final String code;
    private final String label;
    private final String scopeType;
    private final String area;

    Role(String code, String label, String scopeType, String area) {
        this.code = code;
        this.label = label;
        this.scopeType = scopeType;
        this.area = area;
    }

    public String code() {
        return code;
    }

    public String getCode() {
        return code;
    }

    public boolean isStaff() {
        return this != STUDENT;
    }

    public String scopeType() {
        return scopeType;
    }

    public String getLabel() {
        return label;
    }

    public String getArea() {
        return area;
    }

    public static Role fromCode(String code) {
        for (Role role : values()) {
            if (role.code.equals(code)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Unknown role: " + code);
    }

    public static Role fromCodeOrNull(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        String clean = code.strip();
        for (Role role : values()) {
            if (role.code.equals(clean)) {
                return role;
            }
        }
        return null;
    }
}
