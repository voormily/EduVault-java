package com.eduvault.testutil;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Reusable Mockito-based Jakarta Servlet mocks for testing Filters, Servlets, and E2E flows cleanly.
 */
public final class ServletMocks {
    private ServletMocks() {
    }

    public static final class SessionMock {
        public final HttpSession session;
        public final Map<String, Object> attrs = new HashMap<>();
        public final AtomicReference<String> id = new AtomicReference<>("sess-initial");
        public boolean invalidated = false;

        public SessionMock() {
            this.session = mock(HttpSession.class);
            when(session.getId()).thenAnswer(inv -> id.get());
            when(session.getAttribute(anyString())).thenAnswer(inv -> {
                if (invalidated) throw new IllegalStateException("Session invalidated");
                return attrs.get(inv.<String>getArgument(0));
            });
            doAnswer(inv -> {
                if (invalidated) throw new IllegalStateException("Session invalidated");
                String key = inv.getArgument(0);
                Object val = inv.getArgument(1);
                if (val == null) attrs.remove(key);
                else attrs.put(key, val);
                return null;
            }).when(session).setAttribute(anyString(), Mockito.any());
            doAnswer(inv -> {
                invalidated = true;
                attrs.clear();
                return null;
            }).when(session).invalidate();
        }
    }

    public static final class RequestMock {
        public final HttpServletRequest request;
        public final SessionMock sessionMock;
        public final Map<String, String> params = new HashMap<>();
        public final Map<String, Object> attrs = new HashMap<>();
        public final AtomicReference<String> forwardedTo = new AtomicReference<>();

        public RequestMock(String method, String servletPath, String pathInfo, SessionMock sessionMock) {
            this.sessionMock = sessionMock != null ? sessionMock : new SessionMock();
            this.request = mock(HttpServletRequest.class);
            when(request.getMethod()).thenReturn(method);
            when(request.getContextPath()).thenReturn("/eduvault");
            when(request.getServletPath()).thenReturn(servletPath);
            when(request.getPathInfo()).thenReturn(pathInfo);
            when(request.getSession()).thenReturn(this.sessionMock.session);
            when(request.getSession(Mockito.anyBoolean())).thenReturn(this.sessionMock.session);
            when(request.changeSessionId()).thenAnswer(inv -> {
                String next = "sess-rotated-" + System.nanoTime();
                this.sessionMock.id.set(next);
                return next;
            });
            when(request.getParameter(anyString())).thenAnswer(inv -> params.get(inv.<String>getArgument(0)));
            when(request.getAttribute(anyString())).thenAnswer(inv -> attrs.get(inv.<String>getArgument(0)));
            doAnswer(inv -> {
                attrs.put(inv.getArgument(0), inv.getArgument(1));
                return null;
            }).when(request).setAttribute(anyString(), Mockito.any());
            when(request.getRequestDispatcher(anyString())).thenAnswer(inv -> {
                String target = inv.getArgument(0);
                RequestDispatcher rd = mock(RequestDispatcher.class);
                doAnswer(f -> {
                    forwardedTo.set(target);
                    return null;
                }).when(rd).forward(Mockito.any(), Mockito.any());
                return rd;
            });
        }

        public RequestMock withParam(String key, String value) {
            params.put(key, value);
            return this;
        }
    }

    public static final class ResponseMock {
        public final HttpServletResponse response;
        public final AtomicInteger status = new AtomicInteger(200);
        public final AtomicReference<String> errorMessage = new AtomicReference<>();
        public final AtomicReference<String> redirectedTo = new AtomicReference<>();
        public final Map<String, String> headers = new HashMap<>();
        public final StringWriter textBody = new StringWriter();
        public final ByteArrayOutputStream binaryBody = new ByteArrayOutputStream();
        public final AtomicReference<String> contentType = new AtomicReference<>();

        public ResponseMock() throws IOException {
            this.response = mock(HttpServletResponse.class);
            doAnswer(inv -> {
                status.set(inv.getArgument(0));
                return null;
            }).when(response).setStatus(anyInt());
            doAnswer(inv -> {
                status.set(inv.getArgument(0));
                return null;
            }).when(response).sendError(anyInt());
            doAnswer(inv -> {
                status.set(inv.getArgument(0));
                errorMessage.set(inv.getArgument(1));
                return null;
            }).when(response).sendError(anyInt(), anyString());
            doAnswer(inv -> {
                status.set(302);
                redirectedTo.set(inv.getArgument(0));
                return null;
            }).when(response).sendRedirect(anyString());
            doAnswer(inv -> {
                headers.put(inv.getArgument(0), inv.getArgument(1));
                return null;
            }).when(response).setHeader(anyString(), anyString());
            doAnswer(inv -> {
                contentType.set(inv.getArgument(0));
                return null;
            }).when(response).setContentType(anyString());
            PrintWriter pw = new PrintWriter(textBody, true);
            when(response.getWriter()).thenReturn(pw);
            when(response.getOutputStream()).thenReturn(new ServletOutputStream() {
                @Override
                public boolean isReady() {
                    return true;
                }

                @Override
                public void setWriteListener(WriteListener writeListener) {
                }

                @Override
                public void write(int b) {
                    binaryBody.write(b);
                }
            });
        }
    }

    public static ServletContext servletContext() {
        ServletContext ctx = mock(ServletContext.class);
        when(ctx.getRealPath("/")).thenReturn("C:/mock-webapp-root");
        return ctx;
    }
}
