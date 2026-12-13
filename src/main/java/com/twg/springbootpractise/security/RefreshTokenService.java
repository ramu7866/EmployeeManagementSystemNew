
package com.twg.springbootpractise.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.twg.springbootpractise.entity.RefreshToken;
import com.twg.springbootpractise.entity.User;
import com.twg.springbootpractise.repository.RefreshTokenRepository;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    @Value("${jwt.refresh-expiration}")
    private long refreshExpiration;

    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    // Generate secure random token
    public String generateRandomToken() {

        byte[] randomBytes = new byte[64];
        secureRandom.nextBytes(randomBytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);
    }

    // Hash token using SHA-256
    private String hashToken(String token) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return Base64.getEncoder().encodeToString(hash);

        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(
                    "SHA-256 algorithm not available", exception
            );
        }
    }

    // Generate and save refresh token
    @Transactional
    public String createRefreshToken(User user) {

        String rawToken = generateRandomToken();

        RefreshToken refreshToken = new RefreshToken();

        refreshToken.setTokenHash(hashToken(rawToken));
        refreshToken.setUser(user);
        refreshToken.setExpiryDate(
                Instant.now().plusMillis(refreshExpiration)
        );
        refreshToken.setRevoked(false);

        refreshTokenRepository.save(refreshToken);

        
        return rawToken;
    }
    
    public User getUserFromRefreshToken(String rawToken) {
    	RefreshToken refreshToken=validateRefreshToken(rawToken);
    	return 	refreshToken.getUser();
    }

    
    @Transactional(readOnly = true)
    public RefreshToken validateRefreshToken(String rawToken) {

        String tokenHash = hashToken(rawToken);

        RefreshToken refreshToken = refreshTokenRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid refresh token"
                        )
                );

        if (refreshToken.isRevoked()) {
            throw new IllegalArgumentException(
                    "Refresh token has been revoked"
            );
        }

        if (refreshToken.getExpiryDate().isBefore(Instant.now())) {
            throw new IllegalArgumentException(
                    "Refresh token has expired"
            );
        }

        return refreshToken;
    }
    
    @Transactional
    public void revokeRefreshToken(String rawToken) {
    	RefreshToken refreshToken=validateRefreshToken(rawToken);
    	refreshToken.setRevoked(true);
    	refreshTokenRepository.save(refreshToken);
    }
    
    @Transactional
    public String rotateRefreshToken(String oldRawToken) {
    	
    	RefreshToken oldToken=validateRefreshToken(oldRawToken);
    	
    	oldToken.setRevoked(true);
    	refreshTokenRepository.save(oldToken);
    	
    	
    	return createRefreshToken(oldToken.getUser());
    	
    }
}
