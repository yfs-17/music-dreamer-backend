package com.music.common.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtUtilsTest {

    private static final String SECRET = "0123456789abcdef0123456789abcdef";

    private final JwtUtils jwtUtils = new JwtUtils(SECRET, 3600);

    @Test
    void createTokenWithRole_shouldCarryUserInfo() {
        String token = jwtUtils.createTokenWithRole(7L, "alice", 3);

        assertTrue(jwtUtils.verify(token));
        assertEquals(7L, jwtUtils.getUserId(token));
        assertEquals("alice", jwtUtils.getUsername(token));
        assertEquals(3, jwtUtils.getRole(token));
        assertTrue(jwtUtils.getRemainingSeconds(token) > 0);
    }

    @Test
    void createTokenWithoutRole_shouldReturnNullRole() {
        // 改造前的老 token 没有 role，按普通用户处理
        String token = jwtUtils.createToken(1L, "bob");

        assertTrue(jwtUtils.verify(token));
        assertNull(jwtUtils.getRole(token));
    }

    @Test
    void tamperedToken_shouldFailVerification() {
        String token = jwtUtils.createTokenWithRole(1L, "alice", 1);

        assertFalse(jwtUtils.verify(token + "x"));
        assertFalse(jwtUtils.verify("not-a-token"));
        assertFalse(jwtUtils.verify(""));
    }

    @Test
    void expiredToken_shouldFailVerification() {
        // 有效期 -1 秒：签发即过期
        JwtUtils expired = new JwtUtils(SECRET, -1);
        String token = expired.createTokenWithRole(1L, "alice", 1);

        assertFalse(expired.verify(token));
        assertEquals(0, expired.getRemainingSeconds(token));
    }

    @Test
    void tokenSignedWithAnotherSecret_shouldFailVerification() {
        JwtUtils other = new JwtUtils("ffffffffffffffffffffffffffffffff", 3600);
        String token = other.createTokenWithRole(1L, "alice", 1);

        assertFalse(jwtUtils.verify(token));
    }
}
