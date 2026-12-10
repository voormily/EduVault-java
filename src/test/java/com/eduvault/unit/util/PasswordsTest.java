package com.eduvault.unit.util;

import com.eduvault.util.Passwords;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordsTest {

    @Test
    void hashProducesSaltedPbkdf2FormatAndMatchesCorrectPassword() {
        String h1 = Passwords.hash("CorrectHorse!2026");
        String h2 = Passwords.hash("CorrectHorse!2026");

        assertNotEquals(h1, h2, "Random salt must produce distinct hashes");
        assertEquals(3, h1.split(":").length);
        assertTrue(h1.startsWith("600000:"));
        assertTrue(Passwords.matches("CorrectHorse!2026", h1));
        assertTrue(Passwords.matches("CorrectHorse!2026", h2));
    }

    @Test
    void matchesRejectsWrongNullAndMalformedInputs() {
        String h = Passwords.hash("SecretPass99");

        assertFalse(Passwords.matches("SecretPass98", h));
        assertFalse(Passwords.matches("secretpass99", h));
        assertFalse(Passwords.matches("", h));
        assertFalse(Passwords.matches(null, h));
        assertFalse(Passwords.matches("SecretPass99", null));
        assertFalse(Passwords.matches("SecretPass99", "not-a-valid-hash"));
        assertFalse(Passwords.matches("SecretPass99", "600000:onlytwo"));
    }
}
