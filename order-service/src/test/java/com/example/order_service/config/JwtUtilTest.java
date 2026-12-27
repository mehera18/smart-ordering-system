package com.example.order_service.config;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtUtilTest {

    @Test
    void issuesAndValidatesAuthCompatibleCompactJwt() {
        JwtUtil jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "jwtSecret", "smartoms-test-secret-with-at-least-32-bytes");
        ReflectionTestUtils.setField(jwtUtil, "jwtExpirationMs", 60_000L);

        String token = jwtUtil.generateToken("portfolio-user");

        assertEquals(2, token.chars().filter(character -> character == '.').count());
        assertEquals("portfolio-user", jwtUtil.extractUsername(token));
        assertTrue(jwtUtil.validateToken(token, "portfolio-user"));
    }
}