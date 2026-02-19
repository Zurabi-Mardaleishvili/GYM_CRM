package edu.epam.rd.autotasks.workload_service.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.security.Key;
import java.util.Base64;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private JwtService jwtService;
    private String secret = "mySecretKeyForTestingPurposesOnlyItShouldBeLongEnough";

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "jwtSecret", secret);
        jwtService.init();
    }

    @Test
    void extractUsername_ReturnsCorrectUsername() {
        String username = "testUser";
        String token = generateToken(username, 1000 * 60);

        String extracted = jwtService.extractUsername(token);

        assertEquals(username, extracted);
    }

    @Test
    void isTokenValid_ReturnsTrueForValidToken() {
        String token = generateToken("testUser", 1000 * 60);

        assertTrue(jwtService.isTokenValid(token));
    }

    @Test
    void isTokenValid_ThrowsExceptionForExpiredToken() {
        String token = generateExpiredToken("testUser");

        org.junit.jupiter.api.Assertions.assertThrows(io.jsonwebtoken.ExpiredJwtException.class, () -> jwtService.isTokenValid(token));
    }

    private String generateToken(String username, long expirationMs) {
        Key key = Keys.hmacShaKeyFor(secret.getBytes());
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    private String generateExpiredToken(String username) {
        Key key = Keys.hmacShaKeyFor(secret.getBytes());
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis() - 1000 * 60 * 10))
                .setExpiration(new Date(System.currentTimeMillis() - 1000 * 60 * 5))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }
}
