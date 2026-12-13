
package com.twg.springbootpractise.entity;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;

import org.junit.jupiter.api.Test;

class RefreshTokenTest {

    @Test
    void testRefreshTokenGettersAndSetters() {

        RefreshToken token = new RefreshToken();

        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");

        Instant expiry = Instant.now().plusSeconds(3600);

        token.setId(10L);
        token.setTokenHash("hashedToken");
        token.setExpiryDate(expiry);
        token.setRevoked(true);
        token.setUser(user);

        assertEquals(10L, token.getId());
        assertEquals("hashedToken", token.getTokenHash());
        assertEquals(expiry, token.getExpiryDate());
        assertTrue(token.isRevoked());
        assertEquals(user, token.getUser());
    }

    @Test
    void testDefaultValues() {

        RefreshToken token = new RefreshToken();

        assertNull(token.getId());
        assertNull(token.getTokenHash());
        assertNull(token.getExpiryDate());
        assertFalse(token.isRevoked());
        assertNull(token.getUser());
    }
}
