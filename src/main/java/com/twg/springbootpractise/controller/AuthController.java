package com.twg.springbootpractise.controller;

import org.springframework.web.bind.annotation.PostMapping;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.http.HttpStatus;


import com.twg.springbootpractise.dto.LoginRequest;
import com.twg.springbootpractise.service.AuthService;
import com.twg.springbootpractise.dto.LoginResponse;
import com.twg.springbootpractise.dto.RefreshTokenRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

@RestController
@RequestMapping("/auth")
public class AuthController {

	private final AuthService authService;
	
	public AuthController(AuthService authService) {
		this.authService=authService;
	}
	
	
	@Operation(
		    summary = "User login",
		    description = "Authenticates user credentials and generates access token and refresh token"
		)
		@ApiResponses(value = {
		    @ApiResponse(responseCode = "200", description = "Login successful"),
		    @ApiResponse(responseCode = "401", description = "Invalid username or password")
		})
	@PostMapping("/login")
	 public ResponseEntity<LoginResponse> login(
	            @RequestBody LoginRequest request) {
		AuthService.LoginTokens token=authService.login(request.getUsername(), request.getPassword());
		
		LoginResponse response=new LoginResponse(token.accessToken(),"Bearer",token.refreshToken());
		
		return ResponseEntity.ok(response);
		
		
		
	}
	
	@Operation(
		    summary = "Refresh access token",
		    description = "Generates a new access token and refresh token using a valid refresh token"
		)
		@ApiResponses(value = {
		    @ApiResponse(responseCode = "200", description = "Tokens refreshed successfully"),
		    @ApiResponse(responseCode = "401", description = "Refresh token is invalid, expired or revoked")
		})
	@PostMapping("/refresh")
	public ResponseEntity<LoginResponse> refresh(
	        @RequestBody RefreshTokenRequest request) {

	    AuthService.LoginTokens tokens =
	            authService.refreshAccessToken(request.getRefreshToken());

	    LoginResponse response = new LoginResponse(
	            tokens.accessToken(),
	            "Bearer",
	            tokens.refreshToken()
	    );

	    return ResponseEntity.ok(response);
	}
	
	
	@Operation(
		    summary = "User logout",
		    description = "Logs out the user by revoking the refresh token and blacklisting the access token"
		)
	@SecurityRequirement(name = "bearerAuth")
		@ApiResponses(value = {
		    @ApiResponse(responseCode = "200", description = "Logout successful"),
		    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired token")
		})
	@PostMapping("/logout")
	public ResponseEntity<String>logout(
	        @RequestHeader("Authorization") String authorizationHeader,
	        @RequestBody RefreshTokenRequest request) {

	    if (authorizationHeader == null ||
	            !authorizationHeader.startsWith("Bearer ")) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
	                .body("Missing or invalid Bearer token");
	    }

	    String accessToken = authorizationHeader.substring(7);

	    authService.logout(request.getRefreshToken(), accessToken);

	    return ResponseEntity.ok("Logout successful");
	}
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<String> handleInvalidToken(
	        IllegalArgumentException exception) {

	    return ResponseEntity
	            .status(HttpStatus.UNAUTHORIZED)
	            .body(exception.getMessage());
	}
	
	
	
}
