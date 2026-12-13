package com.twg.springbootpractise.dto;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class LoginResponseTest {

    @Test
    void testLoginResponseConstructorAndGetters() {

        LoginResponse response = new LoginResponse(
                "access-token",
                "Bearer",
                "refresh-token"
        );

        assertEquals("access-token", response.getToken());

        assertEquals("Bearer", response.getTokenType());

        assertEquals("refresh-token", response.getRefreshToken());
    }

    @Test
    void testLoginResponseWithNullValues() {

        LoginResponse response = new LoginResponse(null, null, null);

        assertNull(response.getToken());
        assertNull(response.getTokenType());
        assertNull(response.getRefreshToken());
    }
}