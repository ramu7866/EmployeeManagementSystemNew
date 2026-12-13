package com.twg.springbootpractise.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.twg.springbootpractise.entity.RefreshToken;
import com.twg.springbootpractise.entity.User;
import com.twg.springbootpractise.repository.RefreshTokenRepository;

@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest {

    @Mock
    private RefreshTokenRepository repository;

    @InjectMocks
    private RefreshTokenService service;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "refreshExpiration", 60000L);
    }
    
    
    @Test
    void testGenerateRandomToken() {

        String token1 = service.generateRandomToken();
        String token2 = service.generateRandomToken();

        assertNotNull(token1);
        assertNotNull(token2);
        assertNotEquals(token1, token2);
    }
    
    @Test
    void testCreateRefreshToken() {
    	User user=new User();
    	String token=service.createRefreshToken(user);
    	assertNotNull(token);
    	assertFalse(token.isEmpty());
    	verify(repository).save(any(RefreshToken.class));
    	
    }
    
    @Test
    void testValidateRefreshToken() throws Exception {

        String rawToken = "test-refresh-token";
        String tokenHash = java.util.Base64.getEncoder().encodeToString(
                java.security.MessageDigest.getInstance("SHA-256")
                        .digest(rawToken.getBytes(java.nio.charset.StandardCharsets.UTF_8))
        );

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setTokenHash(tokenHash);
        refreshToken.setRevoked(false);
        refreshToken.setExpiryDate(Instant.now().plusSeconds(3600));

        when(repository.findByTokenHash(tokenHash))
                .thenReturn(Optional.of(refreshToken));

        RefreshToken result = service.validateRefreshToken(rawToken);

        assertNotNull(result);
        assertFalse(result.isRevoked());
    }
    
    @Test
    void testInvalidRefreshToken() throws Exception {

        String rawToken = "invalid-token";
       

        when(repository.findByTokenHash(anyString()))
                .thenReturn(Optional.empty());

        
        assertThrows(IllegalArgumentException.class,
                () -> service.validateRefreshToken(rawToken));
    }
    
    
    @Test
    void testRevokedRefreshToken() throws Exception {

        String rawToken = "revoked-token";

        String tokenHash = java.util.Base64.getEncoder().encodeToString(
                java.security.MessageDigest.getInstance("SHA-256")
                        .digest(rawToken.getBytes(java.nio.charset.StandardCharsets.UTF_8))
        );

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setTokenHash(tokenHash);
        refreshToken.setRevoked(true);
        refreshToken.setExpiryDate(Instant.now().plusSeconds(3600));

        when(repository.findByTokenHash(tokenHash))
                .thenReturn(Optional.of(refreshToken));

        assertThrows(IllegalArgumentException.class,
                () -> service.validateRefreshToken(rawToken));
    }
    
    
    @Test
    void testExpiredRefreshToken() throws Exception {

        String rawToken = "revoked-token";

        String tokenHash = java.util.Base64.getEncoder().encodeToString(
                java.security.MessageDigest.getInstance("SHA-256")
                        .digest(rawToken.getBytes(java.nio.charset.StandardCharsets.UTF_8))
        );

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setTokenHash(tokenHash);
        refreshToken.setRevoked(false);
        refreshToken.setExpiryDate(Instant.now().minusSeconds(60));

        when(repository.findByTokenHash(tokenHash))
                .thenReturn(Optional.of(refreshToken));

        assertThrows(IllegalArgumentException.class,
                () -> service.validateRefreshToken(rawToken));
    }
    
    
    @Test
    void testRevokeRefreshToken() throws Exception {

        String rawToken = "revoke-token";

        String tokenHash = java.util.Base64.getEncoder().encodeToString(
                java.security.MessageDigest.getInstance("SHA-256")
                        .digest(rawToken.getBytes(java.nio.charset.StandardCharsets.UTF_8))
        );

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setTokenHash(tokenHash);
        refreshToken.setRevoked(false);
        refreshToken.setExpiryDate(Instant.now().plusSeconds(3600));

        when(repository.findByTokenHash(tokenHash))
                .thenReturn(Optional.of(refreshToken));

        service.revokeRefreshToken(rawToken);

        assertTrue(refreshToken.isRevoked());
        verify(repository).save(refreshToken);
    }
    
    
    @Test
    void testRotateRefreshToken() throws Exception {

        String oldRawToken = "old-refresh-token";

        String tokenHash = java.util.Base64.getEncoder().encodeToString(
                java.security.MessageDigest.getInstance("SHA-256")
                        .digest(oldRawToken.getBytes(java.nio.charset.StandardCharsets.UTF_8))
        );

        User user = new User();

        RefreshToken oldToken = new RefreshToken();
        oldToken.setTokenHash(tokenHash);
        oldToken.setUser(user);
        oldToken.setRevoked(false);
        oldToken.setExpiryDate(Instant.now().plusSeconds(3600));

        when(repository.findByTokenHash(tokenHash))
                .thenReturn(Optional.of(oldToken));

        String newToken = service.rotateRefreshToken(oldRawToken);

        assertNotNull(newToken);
        assertNotEquals(oldRawToken, newToken);
        assertTrue(oldToken.isRevoked());

        verify(repository, times(2)).save(any(RefreshToken.class));
    }
    
    
    @Test
    void testGetUserFromRefreshToken() throws Exception {

        String rawToken = "user-refresh-token";

        String tokenHash = java.util.Base64.getEncoder().encodeToString(
                java.security.MessageDigest.getInstance("SHA-256")
                        .digest(rawToken.getBytes(java.nio.charset.StandardCharsets.UTF_8))
        );

        User user = new User();
        user.setUsername("testuser");

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setTokenHash(tokenHash);
        refreshToken.setUser(user);
        refreshToken.setRevoked(false);
        refreshToken.setExpiryDate(Instant.now().plusSeconds(3600));

        when(repository.findByTokenHash(tokenHash))
                .thenReturn(Optional.of(refreshToken));

        User result = service.getUserFromRefreshToken(rawToken);

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        assertSame(user, result);
    }
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
}