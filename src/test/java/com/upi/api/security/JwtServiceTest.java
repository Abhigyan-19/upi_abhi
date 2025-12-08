package com.upi.api.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    // 32+ char secret for HS256
    private static final String SECRET = "012345678901234567890123456789012345";
    private static final long EXP_MS = 60_000;

    @Test
    void generateAndValidateToken_success() {
        JwtService svc = new JwtService(SECRET, EXP_MS);
        String token = svc.generateToken("alice");
        assertNotNull(token);
        String username = svc.validateAndGetUsername(token);
        assertEquals("alice", username);
    }

    @Test
    void validateAndGetUsername_invalidToken_returnsNull() {
        JwtService svc = new JwtService(SECRET, EXP_MS);
        String invalid = "not.a.valid.token";
        String username = svc.validateAndGetUsername(invalid);
        assertNull(username);
    }
}
