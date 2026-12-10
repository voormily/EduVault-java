package com.eduvault.unit.web;

import com.eduvault.model.Assignment;
import com.eduvault.model.Role;
import com.eduvault.model.Scope;
import com.eduvault.model.User;
import com.eduvault.service.AccountService;
import com.eduvault.service.AuthException;
import com.eduvault.service.AuthService;
import com.eduvault.service.RoleService;
import com.eduvault.testutil.ServletMocks.RequestMock;
import com.eduvault.testutil.ServletMocks.ResponseMock;
import com.eduvault.testutil.ServletMocks.SessionMock;
import com.eduvault.web.ForgotPasswordServlet;
import com.eduvault.web.LoginServlet;
import com.eduvault.web.LogoutServlet;
import com.eduvault.web.RegisterServlet;
import com.eduvault.web.ResendVerificationServlet;
import com.eduvault.web.ResetPasswordServlet;
import com.eduvault.web.VerifyServlet;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class AuthAndAccountServletsTest {

    @Test
    void loginAndLogoutManageSessionStateAndRedirects() throws Exception {
        User u = new User(12, "stu@edu.local", "Student Name", "hash", true, true);
        List<Assignment> stuRoles = List.of(new Assignment(1, 12, Role.STUDENT, new Scope(2, 2, 1, "SE")));
        AuthService.UnverifiedException unvEx = mock(AuthService.UnverifiedException.class);
        when(unvEx.emailFailed()).thenReturn(false);
        try (MockedConstruction<AuthService> authMock = mockConstruction(AuthService.class, (svc, ctx) -> {
            when(svc.login("stu@edu.local", "Good1234!")).thenReturn(u);
            when(svc.login("stu@edu.local", "BadPass")).thenThrow(new AuthException("Invalid email or password."));
            when(svc.login("unv@edu.local", "Good1234!")).thenThrow(unvEx);
        });
             MockedConstruction<RoleService> roleMock = mockConstruction(RoleService.class, (svc, ctx) -> {
                 when(svc.current(12)).thenReturn(java.util.Optional.of(new RoleService.Current(u, stuRoles)));
                 when(svc.lastRole(12)).thenReturn(java.util.Optional.empty());
             })) {
            LoginServlet login = new LoginServlet();

            SessionMock sess = new SessionMock();
            String oldId = sess.id.get();
            RequestMock okPost = new RequestMock("POST", "/login", null, sess)
                    .withParam("email", "stu@edu.local")
                    .withParam("password", "Good1234!");
            ResponseMock okRes = new ResponseMock();
            login.service(okPost.request, okRes.response);
            assertEquals("/eduvault/student", okRes.redirectedTo.get());
            assertEquals(12, sess.attrs.get("userId"));
            assertEquals("Student Name", sess.attrs.get("userName"));
            assertEquals("student", sess.attrs.get("activeRole"));
            assertNotEquals(oldId, sess.id.get(), "Login must rotate session id");

            RequestMock badPost = new RequestMock("POST", "/login", null, new SessionMock())
                    .withParam("email", "stu@edu.local")
                    .withParam("password", "BadPass");
            ResponseMock badRes = new ResponseMock();
            login.service(badPost.request, badRes.response);
            assertEquals("Invalid email or password.", badPost.attrs.get("error"));
            assertEquals("/WEB-INF/views/login.jsp", badPost.forwardedTo.get());

            SessionMock unvSess = new SessionMock();
            RequestMock unvPost = new RequestMock("POST", "/login", null, unvSess)
                    .withParam("email", "unv@edu.local")
                    .withParam("password", "Good1234!");
            ResponseMock unvRes = new ResponseMock();
            login.service(unvPost.request, unvRes.response);
            assertEquals("/eduvault/verify/resend", unvRes.redirectedTo.get());
            assertNull(unvSess.attrs.get("userId"));
            assertEquals("unv@edu.local", unvSess.attrs.get("pendingEmail"));

            LogoutServlet logout = new LogoutServlet();
            RequestMock outReq = new RequestMock("POST", "/logout", null, sess);
            ResponseMock outRes = new ResponseMock();
            logout.service(outReq.request, outRes.response);
            assertTrue(sess.invalidated);
            assertEquals("/eduvault/login", outRes.redirectedTo.get());
        }
    }

    @Test
    void registerVerifyAndResendFlowWorkThroughServlets() throws Exception {
        try (MockedConstruction<AuthService> authMock = mockConstruction(AuthService.class, (svc, ctx) -> {
            when(svc.listPrograms()).thenReturn(List.of());
            when(svc.register(anyString(), anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(true);
            when(svc.verify("good")).thenReturn(true);
            when(svc.verify("bad")).thenReturn(false);
            when(svc.secondsUntilResend("a@edu.local")).thenReturn(60);
            when(svc.resend("a@edu.local")).thenReturn(true);
        })) {
            RegisterServlet reg = new RegisterServlet();
            SessionMock regSess = new SessionMock();
            RequestMock regPost = new RequestMock("POST", "/register", null, regSess)
                    .withParam("fullName", "New User").withParam("email", "a@edu.local")
                    .withParam("password", "Pass1234!").withParam("confirm", "Pass1234!")
                    .withParam("programId", "1").withParam("entryYear", "2024");
            ResponseMock regRes = new ResponseMock();
            reg.service(regPost.request, regRes.response);
            assertEquals("a@edu.local", regSess.attrs.get("pendingEmail"));
            assertEquals("/eduvault/verify/resend", regRes.redirectedTo.get());

            VerifyServlet verify = new VerifyServlet();
            RequestMock vOk = new RequestMock("GET", "/verify", null, null).withParam("token", "good");
            ResponseMock vRes = new ResponseMock();
            verify.service(vOk.request, vRes.response);
            assertEquals("/WEB-INF/views/message.jsp", vOk.forwardedTo.get());
            assertTrue(String.valueOf(vOk.attrs.get("message")).contains("Email verified"));

            ResendVerificationServlet resend = new ResendVerificationServlet();
            RequestMock rGet = new RequestMock("GET", "/verify/resend", null, regSess);
            ResponseMock rRes = new ResponseMock();
            resend.service(rGet.request, rRes.response);
            assertEquals(60, rGet.attrs.get("waitSeconds"));
            assertEquals("/WEB-INF/views/verify-pending.jsp", rGet.forwardedTo.get());
        }
    }

    @Test
    void forgotAndResetPasswordServletsHandleValidAndExpiredTokens() throws Exception {
        try (MockedConstruction<AccountService> accMock = mockConstruction(AccountService.class, (svc, ctx) -> {
            when(svc.isResetTokenValid("validTok")).thenReturn(true);
            when(svc.isResetTokenValid("oldTok")).thenReturn(false);
            doThrow(new AuthException("Reset link is invalid or has expired.", 410))
                    .when(svc).resetPassword(eq("oldTok"), anyString(), anyString());
            doThrow(new AuthException("Passwords must match.", 400))
                    .when(svc).resetPassword(eq("validTok"), eq("Pass1234!"), eq("Mismatch!"));
        })) {
            ForgotPasswordServlet forgot = new ForgotPasswordServlet();
            RequestMock fPost = new RequestMock("POST", "/password/forgot", null, null)
                    .withParam("email", "any@edu.local");
            ResponseMock fRes = new ResponseMock();
            forgot.service(fPost.request, fRes.response);
            assertEquals("/eduvault/password/forgot?sent=1", fRes.redirectedTo.get());

            ResetPasswordServlet reset = new ResetPasswordServlet();
            RequestMock rGetBad = new RequestMock("GET", "/password/reset", null, null).withParam("token", "oldTok");
            reset.service(rGetBad.request, new ResponseMock().response);
            assertEquals(false, rGetBad.attrs.get("validToken"));

            RequestMock rPostMismatch = new RequestMock("POST", "/password/reset", null, null)
                    .withParam("token", "validTok").withParam("password", "Pass1234!").withParam("confirm", "Mismatch!");
            ResponseMock rResMismatch = new ResponseMock();
            reset.service(rPostMismatch.request, rResMismatch.response);
            assertEquals(400, rResMismatch.status.get());
            assertEquals(true, rPostMismatch.attrs.get("validToken"));

            RequestMock rPostExpired = new RequestMock("POST", "/password/reset", null, null)
                    .withParam("token", "oldTok").withParam("password", "Pass1234!").withParam("confirm", "Pass1234!");
            ResponseMock rResExpired = new ResponseMock();
            reset.service(rPostExpired.request, rResExpired.response);
            assertEquals(410, rResExpired.status.get());
            assertEquals(false, rPostExpired.attrs.get("validToken"));

            RequestMock rPostOk = new RequestMock("POST", "/password/reset", null, null)
                    .withParam("token", "validTok").withParam("password", "Pass1234!").withParam("confirm", "Pass1234!");
            ResponseMock rResOk = new ResponseMock();
            reset.service(rPostOk.request, rResOk.response);
            assertEquals("/eduvault/login?reset=1", rResOk.redirectedTo.get());
        }
    }
}
