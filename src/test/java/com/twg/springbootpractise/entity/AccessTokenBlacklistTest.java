package com.twg.springbootpractise.entity;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;

import org.junit.jupiter.api.Test;

class AccessTokenBlacklistTest {

    @Test
    void testGettersAndSetters() {

        AccessTokenBlacklist blacklist = new AccessTokenBlacklist();

        Instant expiry = Instant.now().plusSeconds(3600);

        blacklist.setTokenId("token-123");
        blacklist.setExpiryDate(expiry);

        assertNull(blacklist.getId());
        assertEquals("token-123", blacklist.getTokenId());
        assertEquals(expiry, blacklist.getExpiryDate());
    }
}