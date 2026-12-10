package com.eduvault.unit.web;

import com.eduvault.testutil.ServletMocks.RequestMock;
import com.eduvault.testutil.ServletMocks.ResponseMock;
import com.eduvault.testutil.ServletMocks.SessionMock;
import com.eduvault.web.CsrfFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.Part;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CsrfFilterTest {

    private final CsrfFilter filter = new CsrfFilter();

    @Test
    void getRequestGeneratesCsrfTokenInSessionAndContinuesChain() throws Exception {
        SessionMock sess = new SessionMock();
        RequestMock req = new RequestMock("GET", "/login", null, sess);
        ResponseMock res = new ResponseMock();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(req.request, res.response, chain);

        assertNotNull(sess.attrs.get("csrf"));
        verify(chain).doFilter(req.request, res.response);
    }

    @Test
    void postWithoutOrWithWrongCsrfTokenIsRejectedWith403() throws Exception {
        SessionMock sess = new SessionMock();
        sess.attrs.put("csrf", "expected-secret-token");
        FilterChain chain = mock(FilterChain.class);

        RequestMock missing = new RequestMock("POST", "/login", null, sess);
        ResponseMock res1 = new ResponseMock();
        filter.doFilter(missing.request, res1.response, chain);
        assertEquals(403, res1.status.get());

        RequestMock wrong = new RequestMock("POST", "/login", null, sess).withParam("csrf", "wrong");
        ResponseMock res2 = new ResponseMock();
        filter.doFilter(wrong.request, res2.response, chain);
        assertEquals(403, res2.status.get());

        verify(chain, never()).doFilter(missing.request, res1.response);
        verify(chain, never()).doFilter(wrong.request, res2.response);
    }

    @Test
    void postWithMatchingParameterOrMultipartCsrfPasses() throws Exception {
        SessionMock sess = new SessionMock();
        sess.attrs.put("csrf", "valid-csrf-xyz");
        FilterChain chain = mock(FilterChain.class);

        RequestMock formPost = new RequestMock("POST", "/login", null, sess).withParam("csrf", "valid-csrf-xyz");
        ResponseMock res1 = new ResponseMock();
        filter.doFilter(formPost.request, res1.response, chain);
        verify(chain).doFilter(formPost.request, res1.response);

        RequestMock multipartPost = new RequestMock("POST", "/materials/submit", null, sess);
        when(multipartPost.request.getContentType()).thenReturn("multipart/form-data; boundary=abc");
        Part csrfPart = mock(Part.class);
        when(csrfPart.getInputStream()).thenReturn(
                new ByteArrayInputStream("valid-csrf-xyz".getBytes(StandardCharsets.UTF_8)));
        when(multipartPost.request.getPart("csrf")).thenReturn(csrfPart);

        ResponseMock res2 = new ResponseMock();
        filter.doFilter(multipartPost.request, res2.response, chain);
        verify(chain).doFilter(multipartPost.request, res2.response);
    }
}
