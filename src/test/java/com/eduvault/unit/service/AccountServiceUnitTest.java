package com.eduvault.unit.service;

import com.eduvault.dao.PasswordResetDao;
import com.eduvault.dao.StructureDao;
import com.eduvault.dao.UserDao;
import com.eduvault.model.User;
import com.eduvault.service.AccountService;
import com.eduvault.service.AuthException;
import com.eduvault.util.Db;
import com.eduvault.util.Passwords;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import java.sql.Connection;
import java.util.Optional;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AccountServiceUnitTest {

    @Test
    void updateFullNameValidatesBoundsAndCommitsLog() throws Exception {
        Connection conn = mock(Connection.class);
        User user = new User(7, "s@edu.local", "Old Name", "hash", true, true);

        try (MockedStatic<Db> db = mockStatic(Db.class);
             MockedConstruction<UserDao> uDao = mockConstruction(UserDao.class,
                     (dao, ctx) -> when(dao.findById(conn, 7)).thenReturn(Optional.of(user)));
             MockedConstruction<PasswordResetDao> rDao = mockConstruction(PasswordResetDao.class);
             MockedConstruction<StructureDao> sDao = mockConstruction(StructureDao.class)) {
            db.when(Db::getConnection).thenReturn(conn);
            AccountService svc = new AccountService();

            assertThrows(AuthException.class, () -> svc.updateFullName(7, "A"));
            assertThrows(AuthException.class, () -> svc.updateFullName(7, "x".repeat(121)));

            String updated = svc.updateFullName(7, "  Abebe Kebede  ");
            assertEquals("Abebe Kebede", updated);
            verify(uDao.constructed().get(0)).updateFullName(conn, 7, "Abebe Kebede");
            verify(conn).commit();
        }
    }

    @Test
    void changePasswordVerifiesCurrentPasswordAndRejectsWeakOrIdentical() throws Exception {
        Connection conn = mock(Connection.class);
        String oldHash = Passwords.hash("OldSecret1!");
        User user = new User(7, "s@edu.local", "Student", oldHash, true, true);

        try (MockedStatic<Db> db = mockStatic(Db.class);
             MockedConstruction<UserDao> uDao = mockConstruction(UserDao.class,
                     (dao, ctx) -> when(dao.findById(conn, 7)).thenReturn(Optional.of(user)));
             MockedConstruction<PasswordResetDao> rDao = mockConstruction(PasswordResetDao.class);
             MockedConstruction<StructureDao> sDao = mockConstruction(StructureDao.class)) {
            db.when(Db::getConnection).thenReturn(conn);
            AccountService svc = new AccountService();

            assertThrows(AuthException.class, () -> svc.changePassword(7, "", "NewPass123!", "NewPass123!", "s1"));
            assertThrows(AuthException.class, () -> svc.changePassword(7, "WrongPass1!", "NewPass123!", "NewPass123!", "s1"));
            assertThrows(AuthException.class, () -> svc.changePassword(7, "OldSecret1!", "OldSecret1!", "OldSecret1!", "s1"));
            assertThrows(AuthException.class, () -> svc.changePassword(7, "OldSecret1!", "short", "short", "s1"));
            assertThrows(AuthException.class, () -> svc.changePassword(7, "OldSecret1!", "NewPass123!", "Mismatch123!", "s1"));

            svc.changePassword(7, "OldSecret1!", "NewPass123!", "NewPass123!", "s1");
            verify(uDao.constructed().get(0)).updatePasswordHash(eq(conn), eq(7), argThat(h -> Passwords.matches("NewPass123!", h)));
            verify(conn).commit();
        }
    }

    @Test
    void forgotAndResetPasswordEnforceCooldownSingleUseAndNonEnumeration() throws Exception {
        Connection conn = mock(Connection.class);
        User verified = new User(7, "s@edu.local", "Student", "hash", true, true);

        try (MockedStatic<Db> db = mockStatic(Db.class);
             MockedConstruction<UserDao> uDao = mockConstruction(UserDao.class, (dao, ctx) -> {
                 when(dao.findByEmail(conn, "s@edu.local")).thenReturn(Optional.of(verified));
                 when(dao.findByEmail(conn, "missing@edu.local")).thenReturn(Optional.empty());
             });
             MockedConstruction<PasswordResetDao> rDao = mockConstruction(PasswordResetDao.class, (dao, ctx) -> {
                 when(dao.secondsUntilResend(conn, 7)).thenReturn(0, 45);
                 when(dao.consume(eq(conn), anyString())).thenReturn(OptionalInt.of(7), OptionalInt.empty());
             });
             MockedConstruction<StructureDao> sDao = mockConstruction(StructureDao.class)) {
            db.when(Db::getConnection).thenReturn(conn);
            AccountService svc = new AccountService();

            assertThrows(AuthException.class, () -> svc.requestPasswordReset("invalid"));
            svc.requestPasswordReset("missing@edu.local");
            svc.requestPasswordReset("s@edu.local"); // issues token once
            svc.requestPasswordReset("s@edu.local"); // suppressed silently by cooldown (45s)

            verify(rDao.constructed().get(0), times(1)).insert(eq(conn), eq(7), anyString());

            svc.resetPassword("tok1", "NewReset123!", "NewReset123!");
            AuthException expired = assertThrows(AuthException.class,
                    () -> svc.resetPassword("tok1", "NewReset123!", "NewReset123!"));
            assertEquals(410, expired.status());
        }
    }
}
