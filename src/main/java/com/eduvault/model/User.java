package com.eduvault.model;

/** A row of the users table (the columns needed for authentication). */
public record User(int id, String email, String fullName, String passwordHash,
                   boolean active, boolean emailVerified) {
}
