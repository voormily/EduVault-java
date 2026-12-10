package com.eduvault.unit.web;

import com.eduvault.testutil.ServletMocks.SessionMock;
import com.eduvault.web.SessionRegistry;
import jakarta.servlet.http.HttpSessionEvent;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SessionRegistryTest {

    @Test
    void tracksSessionIdRotationAndInvalidatesOnlyTargetUserSessions() {
        SessionRegistry registry = new SessionRegistry();
        SessionMock s1 = new SessionMock();
        s1.id.set("s1-old");
        s1.attrs.put("userId", 101);

        SessionMock s2 = new SessionMock();
        s2.id.set("s2");
        s2.attrs.put("userId", 101);

        SessionMock otherUser = new SessionMock();
        otherUser.id.set("s3");
        otherUser.attrs.put("userId", 202);

        registry.sessionCreated(new HttpSessionEvent(s1.session));
        registry.sessionCreated(new HttpSessionEvent(s2.session));
        registry.sessionCreated(new HttpSessionEvent(otherUser.session));

        // Simulate req.changeSessionId()
        s1.id.set("s1-rotated");
        registry.sessionIdChanged(new HttpSessionEvent(s1.session), "s1-old");

        // Invalidate other sessions of user 101 while keeping s1-rotated alive
        SessionRegistry.invalidateOthers(101, "s1-rotated");
        assertFalse(s1.invalidated, "Current session must remain valid");
        assertTrue(s2.invalidated, "Other session for same user must be invalidated");
        assertFalse(otherUser.invalidated, "Different user session must not be touched");

        // Invalidate all sessions of user 101 (e.g. password reset)
        SessionRegistry.invalidateAll(101);
        assertTrue(s1.invalidated);
        assertFalse(otherUser.invalidated);

        registry.sessionDestroyed(new HttpSessionEvent(otherUser.session));
    }
}
