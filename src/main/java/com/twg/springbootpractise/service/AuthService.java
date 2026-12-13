package com.twg.springbootpractise.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

import com.twg.springbootpractise.entity.User;
import com.twg.springbootpractise.repository.UserRepository;
import com.twg.springbootpractise.security.JwtService;
import com.twg.springbootpractise.security.RefreshTokenService;
import com.twg.springbootpractise.security.AccessTokenBlacklistService;


@Service
public class AuthService {
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;
	  private final RefreshTokenService refreshTokenService;
	    private final UserRepository userRepository;
	    private final AccessTokenBlacklistService accessTokenBlacklistService;
	
	public AuthService(AuthenticationManager authenticationManager, JwtService jwtService,RefreshTokenService refreshTokenService, UserRepository userRepository, AccessTokenBlacklistService accessTokenBlacklistService) {
		this.authenticationManager=authenticationManager;
		this.jwtService=jwtService;
		this.refreshTokenService=refreshTokenService;
		this.userRepository=userRepository;
		this.accessTokenBlacklistService = accessTokenBlacklistService;
	}
	
	public LoginTokens login(String username, String password) {
		authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username,password));
		
		String accessToken=jwtService.generateToken(username);
		
		User user=userRepository.findByUsername(username).orElseThrow(()-> new IllegalArgumentException("user not found"));
		
		String refreshToken = refreshTokenService.createRefreshToken(user);
		return new LoginTokens(accessToken, refreshToken);
		
		
		
	}
	public record LoginTokens(String accessToken, String refreshToken) {};
	
	public LoginTokens refreshAccessToken(String rawReFreshToken) {
		User user=refreshTokenService.getUserFromRefreshToken(rawReFreshToken);
		
		String newRefreshToken= refreshTokenService.rotateRefreshToken(rawReFreshToken);
			
		String newAccessToken=jwtService.generateToken(user.getUsername());
		
		return new LoginTokens(newAccessToken, newRefreshToken);
		
		
	}
	public void logout(String refreshToken, String accessToken) {
		refreshTokenService.revokeRefreshToken(refreshToken);
		String tokenId=jwtService.extractTokenId(accessToken);
		java.time.Instant expiryDate=jwtService.extractExpiration(accessToken);
		accessTokenBlacklistService.blacklistToken(tokenId, expiryDate);
		
	}
	
	
}
