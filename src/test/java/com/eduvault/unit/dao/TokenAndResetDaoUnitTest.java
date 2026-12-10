package com.eduvault.unit.dao;

import com.eduvault.dao.PasswordResetDao;
import com.eduvault.dao.TokenDao;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TokenDao and PasswordResetDao (covering MySQL-specific
 * INTERVAL / TIMESTAMPDIFF SQL).
 */
class TokenAndResetDaoUnitTest {

    @Test
    void tokenDaoInsertCooldownAndConsumeBehaveAsExpected() throws Exception {
        Connection c = mock(Connection.class);
        PreparedStatement psInsert = mock(PreparedStatement.class);
        PreparedStatement psCooldown = mock(PreparedStatement.class);
        PreparedStatement psFind = mock(PreparedStatement.class);
        PreparedStatement psUse = mock(PreparedStatement.class);
        ResultSet rsCooldown = mock(ResultSet.class);
        ResultSet rsFind = mock(ResultSet.class);

        when(c.prepareStatement(contains("INSERT INTO email_tokens"))).thenReturn(psInsert);
        when(c.prepareStatement(contains("SELECT COUNT(*)"))).thenReturn(psCooldown);
        when(c.prepareStatement(contains("SELECT user_id FROM email_tokens"))).thenReturn(psFind);
        when(c.prepareStatement(contains("UPDATE email_tokens SET used_at"))).thenReturn(psUse);

        when(psCooldown.executeQuery()).thenReturn(rsCooldown);
        when(rsCooldown.next()).thenReturn(true);
        // sent=2 -> cooldown=120s, elapsed=50s -> remaining=70s
        when(rsCooldown.getInt(1)).thenReturn(2);
        when(rsCooldown.getInt(2)).thenReturn(50);

        when(psFind.executeQuery()).thenReturn(rsFind);
        when(rsFind.next()).thenReturn(true, false);
        when(rsFind.getInt(1)).thenReturn(19);
        when(psUse.executeUpdate()).thenReturn(1);

        TokenDao dao = new TokenDao();
        dao.insert(c, 19, "hash64");
        verify(psInsert).setInt(3, TokenDao.LIFETIME_MINUTES);
        verify(psInsert).executeUpdate();

        assertEquals(70, dao.secondsUntilResend(c, 19));
        assertEquals(OptionalInt.of(19), dao.consume(c, "hash64"));
        assertEquals(OptionalInt.empty(), dao.consume(c, "missing"));
    }

    @Test
    void passwordResetDaoInsertCooldownValidateAndConsumeBehaveAsExpected() throws Exception {
        Connection c = mock(Connection.class);
        PreparedStatement psRevokeOld = mock(PreparedStatement.class);
        PreparedStatement psInsert = mock(PreparedStatement.class);
        PreparedStatement psCooldown = mock(PreparedStatement.class);
        PreparedStatement psValid = mock(PreparedStatement.class);
        PreparedStatement psFind = mock(PreparedStatement.class);
        PreparedStatement psUse = mock(PreparedStatement.class);
        ResultSet rsCooldown = mock(ResultSet.class);
        ResultSet rsValid = mock(ResultSet.class);
        ResultSet rsFind = mock(ResultSet.class);

        when(c.prepareStatement(contains("UPDATE password_resets SET used_at = UTC_TIMESTAMP() WHERE user_id")))
                .thenReturn(psRevokeOld);
        when(c.prepareStatement(contains("INSERT INTO password_resets"))).thenReturn(psInsert);
        when(c.prepareStatement(contains("SELECT COUNT(*)"))).thenReturn(psCooldown);
        when(c.prepareStatement(contains("SELECT 1 FROM password_resets"))).thenReturn(psValid);
        when(c.prepareStatement(contains("SELECT user_id FROM password_resets"))).thenReturn(psFind);
        when(c.prepareStatement(contains("UPDATE password_resets SET used_at = UTC_TIMESTAMP() WHERE token_hash")))
                .thenReturn(psUse);

        when(psCooldown.executeQuery()).thenReturn(rsCooldown);
        when(rsCooldown.next()).thenReturn(true);
        when(rsCooldown.getInt(1)).thenReturn(1);
        when(rsCooldown.getInt(2)).thenReturn(15);

        when(psValid.executeQuery()).thenReturn(rsValid);
        when(rsValid.next()).thenReturn(true, false);

        when(psFind.executeQuery()).thenReturn(rsFind);
        when(rsFind.next()).thenReturn(true);
        when(rsFind.getInt(1)).thenReturn(88);
        when(psUse.executeUpdate()).thenReturn(1);

        PasswordResetDao dao = new PasswordResetDao();
        dao.insert(c, 88, "tokhash");
        verify(psRevokeOld).executeUpdate();
        verify(psInsert).setInt(3, PasswordResetDao.LIFETIME_MINUTES);
        assertEquals(45, dao.secondsUntilResend(c, 88));
        assertTrue(dao.isValid(c, "tokhash"));
        assertFalse(dao.isValid(c, "expired"));
        assertEquals(OptionalInt.of(88), dao.consume(c, "tokhash"));
    }
}
