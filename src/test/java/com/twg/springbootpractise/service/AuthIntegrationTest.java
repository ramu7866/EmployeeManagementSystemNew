
package com.twg.springbootpractise.service;

import static org.junit.jupiter.api.Assertions.*;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import com.twg.springbootpractise.entity.User;
import com.twg.springbootpractise.repository.UserRepository;
import com.twg.springbootpractise.security.JwtService;
import com.twg.springbootpractise.security.RefreshTokenService;
import com.twg.springbootpractise.security.AccessTokenBlacklistService;

@SpringBootTest
@Transactional
class AuthIntegrationTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private RefreshTokenService refreshTokenService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private AccessTokenBlacklistService blacklistService;

    // Helper method: Create test user
    private User createTestUser() {

        String username = "testuser-" + UUID.randomUUID();

        User user = new User();
        user.setUsername(username);
        user.setEmail(username + "@test.com");
        user.setPassword(passwordEncoder.encode("password123"));
        user.setRole("ROLE_USER");

        return userRepository.save(user);
    }

    // 1. LOGIN TEST
    @Test
    void testLoginSuccess() {

        // Arrange
        User user = createTestUser();

        // Act
        AuthService.LoginTokens tokens =
                authService.login(user.getUsername(), "password123");

        // Assert
        assertNotNull(tokens);
        assertNotNull(tokens.accessToken());
        assertFalse(tokens.accessToken().isBlank());

        assertNotNull(tokens.refreshToken());
        assertFalse(tokens.refreshToken().isBlank());

        assertEquals(
                user.getUsername(),
                jwtService.extractUsername(tokens.accessToken())
        );

        assertEquals(
                user.getUsername(),
                refreshTokenService
                        .getUserFromRefreshToken(tokens.refreshToken())
                        .getUsername()
        );
    }

    // 2. REFRESH TOKEN TEST
    @Test
    void testRefreshTokenSuccess() {

        // Arrange
        User user = createTestUser();

        AuthService.LoginTokens oldTokens =
                authService.login(user.getUsername(), "password123");

        // Act
        AuthService.LoginTokens newTokens =
                authService.refreshAccessToken(oldTokens.refreshToken());

        // Assert
        assertNotNull(newTokens);
        assertNotNull(newTokens.accessToken());
        assertNotNull(newTokens.refreshToken());

        assertNotEquals(
                oldTokens.refreshToken(),
                newTokens.refreshToken()
        );

        assertEquals(
                user.getUsername(),
                jwtService.extractUsername(newTokens.accessToken())
        );

        // Old refresh token should no longer work
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.refreshAccessToken(oldTokens.refreshToken())
        );
    }

    // 3. LOGOUT TEST
    @Test
    void testLogoutSuccess() {

        // Arrange
        User user = createTestUser();

        AuthService.LoginTokens tokens =
                authService.login(user.getUsername(), "password123");

        String tokenId =
                jwtService.extractTokenId(tokens.accessToken());

        // Act
        authService.logout(
                tokens.refreshToken(),
                tokens.accessToken()
        );

        // Assert: Refresh token should be revoked
        assertThrows(
                IllegalArgumentException.class,
                () -> refreshTokenService
                        .getUserFromRefreshToken(tokens.refreshToken())
        );

        // Verify access token ID was extracted
        assertNotNull(tokenId);
    }
}
