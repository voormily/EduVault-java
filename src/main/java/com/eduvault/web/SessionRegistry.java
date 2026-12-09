package com.eduvault.web;

import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionIdListener;
import jakarta.servlet.http.HttpSessionListener;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tracks active JVM HTTP sessions so password changes and resets can
 * invalidate other sessions for the same user without adding dependencies.
 */
@WebListener
public class SessionRegistry implements HttpSessionListener, HttpSessionIdListener {
    private static final Map<String, HttpSession> SESSIONS = new ConcurrentHashMap<>();

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        HttpSession session = se.getSession();
        SESSIONS.put(session.getId(), session);
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        SESSIONS.remove(se.getSession().getId());
    }

    @Override
    public void sessionIdChanged(HttpSessionEvent event, String oldSessionId) {
        if (oldSessionId != null) {
            SESSIONS.remove(oldSessionId);
        }
        HttpSession session = event.getSession();
        SESSIONS.put(session.getId(), session);
    }

    public static void invalidateOthers(int userId, String keepSessionId) {
        for (Map.Entry<String, HttpSession> entry : SESSIONS.entrySet()) {
            HttpSession s = entry.getValue();
            if (keepSessionId != null && keepSessionId.equals(entry.getKey())) {
                continue;
            }
            try {
                Object uid = s.getAttribute("userId");
                if (uid instanceof Integer id && id == userId) {
                    s.invalidate();
                }
            } catch (IllegalStateException ignored) {
                SESSIONS.remove(entry.getKey());
            }
        }
    }

    public static void invalidateAll(int userId) {
        invalidateOthers(userId, null);
    }
}
