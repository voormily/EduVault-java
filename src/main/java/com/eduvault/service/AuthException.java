package com.eduvault.service;

/** A problem whose message is safe to show to the user. */
public class AuthException extends RuntimeException {
    public AuthException(String message) {
        super(message);
    }
}
