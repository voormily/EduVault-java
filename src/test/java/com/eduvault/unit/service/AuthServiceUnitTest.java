package com.eduvault.unit.service;

import com.eduvault.dao.ProgramDao;
import com.eduvault.dao.TokenDao;
import com.eduvault.dao.UserDao;
import com.eduvault.model.Program;
import com.eduvault.model.User;
import com.eduvault.service.AuthException;
import com.eduvault.service.AuthService;
import com.eduvault.util.Db;
import com.eduvault.util.Passwords;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AuthServiceUnitTest {

    @Test
    void registerRejectsInvalidInputsBeforeOpeningDatabaseConnection() {
        AuthService auth = new AuthService();

        assertThrows(AuthException.class, () -> auth.register("A", "a@b.edu", "Password123", "Password123", "1", "2024"));
        assertThrows(AuthException.class, () -> auth.register("Valid Name", "bad-email", "Password123", "Password123", "1", "2024"));
        assertThrows(AuthException.class, () -> auth.register("Valid Name", "a@b.edu", "short", "short", "1", "2024"));
        assertThrows(AuthException.class, () -> auth.register("Valid Name", "a@b.edu", "Password123", "Different123", "1", "2024"));
        assertThrows(AuthException.class, () -> auth.register("Valid Name", "a@b.edu", "Password123", "Password123", "1", "1999"));
        assertThrows(AuthException.class, () -> auth.register("Valid Name", "a@b.edu", "Password123", "Password123", "abc", "2024"));
    }

    @Test
    void registerCreatesStudentAndTokenWithMockedDaosAndVerifyConsumesToken() throws Exception {
        Connection mockConn = mock(Connection.class);
        Program se = new Program(1, "BSc Software Engineering", 2, 1);

        try (MockedStatic<Db> db = mockStatic(Db.class);
             MockedConstruction<ProgramDao> pDao = mockConstruction(ProgramDao.class,
                     (dao, ctx) -> when(dao.findAll(mockConn)).thenReturn(List.of(se)));
             MockedConstruction<UserDao> uDao = mockConstruction(UserDao.class, (dao, ctx) -> {
                 when(dao.findByEmail(mockConn, "new@edu.local")).thenReturn(Optional.empty());
                 when(dao.insertStudent(eq(mockConn), eq("new@edu.local"), eq("Jane Doe"), anyString(), eq(se), eq(2024)))
                         .thenReturn(42);
             });
             MockedConstruction<TokenDao> tDao = mockConstruction(TokenDao.class,
                     (dao, ctx) -> when(dao.consume(eq(mockConn), anyString())).thenReturn(OptionalInt.of(42)))) {
            db.when(Db::getConnection).thenReturn(mockConn);
            AuthService auth = new AuthService();

            boolean sent = auth.register(" Jane Doe ", " new@edu.local ", "Password123!", "Password123!", "1", "2024");
            assertTrue(sent);
            verify(mockConn).commit();
            verify(tDao.constructed().get(0)).insert(eq(mockConn), eq(42), argThat(h -> h.length() == 64));

            assertFalse(auth.verify("  "));
            assertTrue(auth.verify("raw-token-123"));
            verify(uDao.constructed().get(0)).markEmailVerified(mockConn, 42);
        }
    }

    @Test
    void loginEnforcesPasswordActiveFlagAndEmailVerification() throws Exception {
        Connection mockConn = mock(Connection.class);
        String hash = Passwords.hash("ValidPass123!");
        User activeVerified = new User(10, "stu@edu.local", "Student", hash, true, true);
        User deactivated = new User(11, "off@edu.local", "Disabled", hash, false, true);
        User unverified = new User(12, "unv@edu.local", "Unverified", hash, true, false);

        try (MockedStatic<Db> db = mockStatic(Db.class);
             MockedConstruction<UserDao> uDao = mockConstruction(UserDao.class, (dao, ctx) -> {
                 when(dao.findByEmail(mockConn, "stu@edu.local")).thenReturn(Optional.of(activeVerified));
                 when(dao.findByEmail(mockConn, "off@edu.local")).thenReturn(Optional.of(deactivated));
                 when(dao.findByEmail(mockConn, "unv@edu.local")).thenReturn(Optional.of(unverified));
                 when(dao.findByEmail(mockConn, "missing@edu.local")).thenReturn(Optional.empty());
             });
             MockedConstruction<TokenDao> tDao = mockConstruction(TokenDao.class,
                     (dao, ctx) -> when(dao.secondsUntilResend(mockConn, 12)).thenReturn(30))) {
            db.when(Db::getConnection).thenReturn(mockConn);
            AuthService auth = new AuthService();

            assertEquals(10, auth.login("stu@edu.local", "ValidPass123!").id());
            assertThrows(AuthException.class, () -> auth.login("stu@edu.local", "WrongPass123!"));
            assertThrows(AuthException.class, () -> auth.login("missing@edu.local", "ValidPass123!"));
            assertThrows(AuthException.class, () -> auth.login("off@edu.local", "ValidPass123!"));
            assertThrows(AuthService.UnverifiedException.class, () -> auth.login("unv@edu.local", "ValidPass123!"));
        }
    }
}
