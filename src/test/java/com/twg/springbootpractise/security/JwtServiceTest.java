
package com.twg.springbootpractise.security;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;



import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import io.jsonwebtoken.Claims;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {

        jwtService = new JwtService();

        String secret = Base64.getEncoder().encodeToString(
                "01234567890123456789012345678901"
                .getBytes(StandardCharsets.UTF_8)
        );

        ReflectionTestUtils.setField(jwtService, "secret", secret);
        ReflectionTestUtils.setField(jwtService, "expiration", 60000L);
    }

    @Test
    void testGenerateToken() {

        String token = jwtService.generateToken("admin");

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void testExtractUsername() {

        String token = jwtService.generateToken("admin");

        String username = jwtService.extractUsername(token);

        assertEquals("admin", username);
    }

    @Test
    void testExtractAllClaims() {

        String token = jwtService.generateToken("admin");

        Claims claims = jwtService.extractAllClaims(token);

        assertEquals("admin", claims.getSubject());
        assertNotNull(claims.getId());
        assertNotNull(claims.getExpiration());
    }

    @Test
    void testIsTokenValid() {

        String token = jwtService.generateToken("admin");

        assertTrue(jwtService.isTokenValid(token, "admin"));
    }

    @Test
    void testIsTokenInvalidForDifferentUsername() {

        String token = jwtService.generateToken("admin");

        assertFalse(jwtService.isTokenValid(token, "user"));
    }

    @Test
    void testExtractTokenId() {

        String token = jwtService.generateToken("admin");

        String tokenId = jwtService.extractTokenId(token);

        assertNotNull(tokenId);
        assertFalse(tokenId.isEmpty());
    }

    @Test
    void testExtractExpiration() {

        String token = jwtService.generateToken("admin");

        Instant expiration = jwtService.extractExpiration(token);

        assertTrue(expiration.isAfter(Instant.now()));
    }
    
    @Test
    void testIsTokenExpired() throws InterruptedException {

        ReflectionTestUtils.setField(jwtService, "expiration", 1L);

        String token = jwtService.generateToken("admin");

        Thread.sleep(100);

        assertFalse(jwtService.isTokenValid(token, "admin"));
    }
    
    @Test
    void testInvalidToken() {

        String invalidToken = "invalid.jwt.token";

        assertFalse(jwtService.isTokenValid(invalidToken, "admin"));
    }
    
    
    
    @Test
    void testInvalidSignature() {

       String token=jwtService.generateToken("admin");

        String wrongSecret = Base64.getEncoder().encodeToString(
                "abcdefghijklmnopqrstuvwxyz123456"
                .getBytes(StandardCharsets.UTF_8)
        );

        ReflectionTestUtils.setField(jwtService, "secret", wrongSecret);

        assertFalse(jwtService.isTokenValid(token, "admin"));
    }
    
    @Test
    void testInvalidBase64Secret() {

        String token = jwtService.generateToken("admin");

        ReflectionTestUtils.setField(
                jwtService,
                "secret",
                "invalid-base64-secret!!!"
        );

        assertFalse(jwtService.isTokenValid(token, "admin"));
    }
    
    @Test
    void testIsTokenValidWithNullUsername() {
        String token = jwtService.generateToken("admin");

        assertFalse(jwtService.isTokenValid(token, null));
    }
    
    
    
    
    
    
    
    
    
    
}
