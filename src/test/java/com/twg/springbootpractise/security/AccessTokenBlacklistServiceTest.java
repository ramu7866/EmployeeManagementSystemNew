package com.twg.springbootpractise.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.twg.springbootpractise.entity.AccessTokenBlacklist;
import com.twg.springbootpractise.repository.AccessTokenBlacklistRepository;

@ExtendWith(MockitoExtension.class)
class AccessTokenBlacklistServiceTest {

    @Mock
    private AccessTokenBlacklistRepository repository;

    @InjectMocks
    private AccessTokenBlacklistService service;
    
    @Test
    void testBlacklistNewToken() {

        String tokenId = "token-123";
        Instant expiry = Instant.now().plusSeconds(3600);

        when(repository.findByTokenId(tokenId))
                .thenReturn(Optional.empty());

        service.blacklistToken(tokenId, expiry);

        verify(repository).save(any(AccessTokenBlacklist.class));
    }
    
    
    @Test
    void testBlackListDublicateToken() {
    	
    	String tokenId="token-123";
    	when(repository.findByTokenId(tokenId))
    	.thenReturn(Optional.of(new AccessTokenBlacklist()));
    	service.blacklistToken(tokenId, Instant.now());
    	verify(repository, never()).save(any(AccessTokenBlacklist.class));
    	
    }
    
    @Test
    void testIsblackListedTrue() {
    	
    	String tokenId="token-123";
    	when(repository.findByTokenId(tokenId))
    	.thenReturn(Optional.of(new AccessTokenBlacklist()));
    	boolean result=service.isBlacklisted(tokenId);
    	assertTrue(result);
    	
    	
    }
    
    @Test
    void testIsblackListedFalse() {
    	
    	String tokenId="token-123";
    	when(repository.findByTokenId(tokenId))
    	.thenReturn(Optional.empty());
    	boolean result=service.isBlacklisted(tokenId);
    	assertFalse(result);
    	
    	
    	
    }
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
}