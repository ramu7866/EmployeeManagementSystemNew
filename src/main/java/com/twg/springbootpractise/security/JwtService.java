package com.twg.springbootpractise.security;


import java.util.Date;
import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
	
	@Value("${jwt.secret}")
	private String secret;
	
	@Value("${jwt.expiration}")
	private long expiration;
	
	private SecretKey getSignedKey() {
		byte[] keyBytes=Decoders.BASE64.decode(secret);
		return Keys.hmacShaKeyFor(keyBytes);
	}
	
	public String generateToken(String username) {
		return Jwts.builder()
				.id(java.util.UUID.randomUUID().toString())
				.subject(username)
				.issuedAt(new Date())
				.expiration(new Date(System.currentTimeMillis()+expiration))
				.signWith(getSignedKey())
				.compact();
				
	}
	
	public String extractUsername(String token) {
		return extractAllClaims(token).getSubject();
	}

	public Claims extractAllClaims(String token) {
		
		return Jwts.parser()
				.verifyWith(getSignedKey())
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}
	
	public boolean isTokenValid(String token, String username) {
	    try {
	        String tokenusername = extractUsername(token);
	        return tokenusername.equals(username) && !isTokenExpired(token);
	    } catch (io.jsonwebtoken.JwtException | IllegalArgumentException e) {
	        return false;
	    }
	}

	private boolean isTokenExpired(String token) {
		
		return extractAllClaims(token)
				.getExpiration()
				.before(new Date());
	}
	
	
	public String extractTokenId(String token) {
		return extractAllClaims(token).getId();
	}
	
	public java.time.Instant extractExpiration(String token) {
	    return extractAllClaims(token)
	            .getExpiration()
	            .toInstant();
	}
	
	
	

}
