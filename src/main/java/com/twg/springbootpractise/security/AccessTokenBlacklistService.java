
package com.twg.springbootpractise.security;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.twg.springbootpractise.entity.AccessTokenBlacklist;
import com.twg.springbootpractise.repository.AccessTokenBlacklistRepository;

@Service
public class AccessTokenBlacklistService {

    private final AccessTokenBlacklistRepository repository;

    public AccessTokenBlacklistService(
            AccessTokenBlacklistRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void blacklistToken(String tokenId, Instant expiryDate) {

        if (repository.findByTokenId(tokenId).isPresent()) {
            return;
        }

        AccessTokenBlacklist blacklistedToken =
                new AccessTokenBlacklist();

        blacklistedToken.setTokenId(tokenId);
        blacklistedToken.setExpiryDate(expiryDate);

        repository.save(blacklistedToken);
    }

    @Transactional(readOnly = true)
    public boolean isBlacklisted(String tokenId) {
        return repository.findByTokenId(tokenId).isPresent();
    }
}
