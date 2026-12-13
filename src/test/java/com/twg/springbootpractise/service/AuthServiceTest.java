package com.twg.springbootpractise.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import com.twg.springbootpractise.entity.User;
import com.twg.springbootpractise.repository.UserRepository;
import com.twg.springbootpractise.security.JwtService;
import com.twg.springbootpractise.security.RefreshTokenService;
import com.twg.springbootpractise.security.AccessTokenBlacklistService;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AccessTokenBlacklistService accessTokenBlacklistService;

    @InjectMocks
    private AuthService authService;
    
    @Test
    void testLoginSuccess() {

        User user = new User();

        when(jwtService.generateToken("admin"))
                .thenReturn("access-token");

        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(user));

        when(refreshTokenService.createRefreshToken(user))
                .thenReturn("refresh-token");

        AuthService.LoginTokens result =
                authService.login("admin", "password");

        assertEquals("access-token", result.accessToken());
        assertEquals("refresh-token", result.refreshToken());

        verify(authenticationManager).authenticate(
                any(UsernamePasswordAuthenticationToken.class));
    }
    
    @Test
    void testLoginUserNotFound() {

        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> authService.login("admin", "password"));

        verify(refreshTokenService, never())
                .createRefreshToken(any(User.class));
    }
    
    @Test
    void testRefreshAccessToken() {

        User user = new User();
        user.setUsername("admin");

        when(refreshTokenService.getUserFromRefreshToken("old-refresh"))
                .thenReturn(user);

        when(refreshTokenService.rotateRefreshToken("old-refresh"))
                .thenReturn("new-refresh");

        when(jwtService.generateToken("admin"))
                .thenReturn("new-access");

        AuthService.LoginTokens result =
                authService.refreshAccessToken("old-refresh");

        assertEquals("new-access", result.accessToken());
        assertEquals("new-refresh", result.refreshToken());

        verify(refreshTokenService).rotateRefreshToken("old-refresh");
    }
    
    @Test
    void testRefreshAccessTokenInvalid() {

        when(refreshTokenService.getUserFromRefreshToken("invalid"))
                .thenThrow(new IllegalArgumentException("Invalid refresh token"));

        assertThrows(IllegalArgumentException.class,
                () -> authService.refreshAccessToken("invalid"));

        verify(refreshTokenService, never())
                .rotateRefreshToken(anyString());
    }
    
    @Test
    void testLogoutSuccess() {

        when(jwtService.extractTokenId("access-token"))
                .thenReturn("token-123");

        Instant expiry = Instant.now().plusSeconds(3600);

        when(jwtService.extractExpiration("access-token"))
                .thenReturn(expiry);

        authService.logout("refresh-token", "access-token");

        verify(refreshTokenService).revokeRefreshToken("refresh-token");

        verify(accessTokenBlacklistService)
                .blacklistToken("token-123", expiry);
    }
    
    @Test
    void testLogoutInvalidRefreshToken() {

        doThrow(new IllegalArgumentException("Invalid refresh token"))
                .when(refreshTokenService)
                .revokeRefreshToken("invalid-refresh");

        assertThrows(IllegalArgumentException.class,
                () -> authService.logout("invalid-refresh", "access-token"));

        verifyNoInteractions(accessTokenBlacklistService);
    }
    @Test
    void testLogoutTokenIdExtractionFailure() {

        doNothing().when(refreshTokenService)
                .revokeRefreshToken("refresh-token");

        when(jwtService.extractTokenId("invalid-access"))
                .thenThrow(new io.jsonwebtoken.MalformedJwtException("Invalid token"));

        assertThrows(io.jsonwebtoken.MalformedJwtException.class,
                () -> authService.logout("refresh-token", "invalid-access"));

        verify(refreshTokenService).revokeRefreshToken("refresh-token");
        verifyNoInteractions(accessTokenBlacklistService);
    }
    
    
    
    
}