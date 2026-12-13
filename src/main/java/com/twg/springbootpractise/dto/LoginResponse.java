package com.twg.springbootpractise.dto;

public class LoginResponse {

    private String token;
    private String tokenType;
    private String refreshToken;

    public LoginResponse(String token, String tokenType, String refreshToken) {
        this.token = token;
        this.tokenType = tokenType;
        this.refreshToken = refreshToken;
    }

    public String getToken() {
        return token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public String getRefreshToken() {
        return refreshToken;
    }
}