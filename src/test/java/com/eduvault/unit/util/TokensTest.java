package com.eduvault.unit.util;

import com.eduvault.util.Tokens;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TokensTest {

    @Test
    void randomProducesHighEntropyUrlSafeUniqueTokens() {
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < 100; i++) {
            String t = Tokens.random();
            assertEquals(43, t.length());
            assertTrue(t.matches("[A-Za-z0-9_-]+"), "Token must be URL-safe base64 without padding");
            assertTrue(seen.add(t));
        }
    }

    @Test
    void sha256ProducesDeterministicLowercaseHexDifferentFromInput() {
        String token = "sample-reset-token-123";
        String d1 = Tokens.sha256(token);
        String d2 = Tokens.sha256(token);

        assertEquals(d1, d2);
        assertEquals(64, d1.length());
        assertTrue(d1.matches("[0-9a-f]{64}"));
        assertNotEquals(token, d1);
        assertNotEquals(d1, Tokens.sha256(token + "x"));
    }
}
