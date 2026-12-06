package com.eduvault.service;

import jakarta.servlet.http.HttpServletResponse;

/** A problem whose message is safe to show to the user. */
public class AuthException extends RuntimeException {
    private final int status;

    public AuthException(String message) {
        this(message, HttpServletResponse.SC_BAD_REQUEST);
    }

    public AuthException(String message, int status) {
        super(message);
        this.status = status;
    }

    public static AuthException forbidden(String message) {
        return new AuthException(message, HttpServletResponse.SC_FORBIDDEN);
    }

    public int status() {
        return status;
    }
}
