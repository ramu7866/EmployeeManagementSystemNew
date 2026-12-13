
package com.twg.springbootpractise.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.twg.springbootpractise.dto.LoginRequest;
import com.twg.springbootpractise.dto.RefreshTokenRequest;
import com.twg.springbootpractise.service.AuthService;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @Test
    void testLoginSuccess() {

        LoginRequest request = new LoginRequest();
        request.setUsername("testuser");
        request.setPassword("password");

        AuthService.LoginTokens tokens =
                new AuthService.LoginTokens("access-token", "refresh-token");

        when(authService.login("testuser", "password"))
                .thenReturn(tokens);

        ResponseEntity<?> response = authController.login(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        verify(authService).login("testuser", "password");
    }

    @Test
    void testRefreshSuccess() {

        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken("old-refresh-token");

        AuthService.LoginTokens tokens =
                new AuthService.LoginTokens("new-access-token", "new-refresh-token");

        when(authService.refreshAccessToken("old-refresh-token"))
                .thenReturn(tokens);

        ResponseEntity<?> response = authController.refresh(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        verify(authService).refreshAccessToken("old-refresh-token");
    }

    @Test
    void testLogoutSuccess() {

        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken("refresh-token");

        ResponseEntity<String> response =
                authController.logout("Bearer access-token", request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Logout successful", response.getBody());

        verify(authService).logout("refresh-token", "access-token");
    }

    @Test
    void testLogoutWithInvalidAuthorizationHeader() {

        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken("refresh-token");

        ResponseEntity<String> response =
                authController.logout("Invalid token", request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Missing or invalid Bearer token", response.getBody());

        verify(authService, never()).logout(anyString(), anyString());
    }

    @Test
    void testHandleInvalidToken() {

        IllegalArgumentException exception =
                new IllegalArgumentException("Invalid refresh token");

        ResponseEntity<String> response =
                authController.handleInvalidToken(exception);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Invalid refresh token", response.getBody());
    }
    
    @Test
    void testLogoutWithNullAuthorizationHeader() {

        RefreshTokenRequest request = new RefreshTokenRequest();
        request.setRefreshToken("refresh-token");

        ResponseEntity<String> response =
                authController.logout(null, request);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());

        assertEquals(
                "Missing or invalid Bearer token",
                response.getBody()
        );

        verify(authService, never()).logout(anyString(), anyString());
    }
}
