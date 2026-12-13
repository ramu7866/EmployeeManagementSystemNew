
package com.twg.springbootpractise.security;

import java.io.IOException;

import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;


import com.twg.springbootpractise.dto.LoginResponse;
import com.twg.springbootpractise.entity.User;
import com.twg.springbootpractise.repository.UserRepository;
import tools.jackson.databind.json.JsonMapper;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class GoogleOAuth2SuccessHandler
        implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final JsonMapper jsonMapper;
    private final PasswordEncoder passwordEncoder;

    public GoogleOAuth2SuccessHandler(
            UserRepository userRepository,
            JwtService jwtService,
            RefreshTokenService refreshTokenService,
            JsonMapper jsonMapper,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.jsonMapper = jsonMapper;
        this.passwordEncoder = passwordEncoder;
    }
    

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication)
            throws IOException, ServletException {

        OAuth2User googleUser =
                (OAuth2User) authentication.getPrincipal();

        String email = googleUser.getAttribute("email");
        Boolean emailVerified =
                googleUser.getAttribute("email_verified");

        if (!Boolean.TRUE.equals(emailVerified)) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Google email is not verified"
            );
            return;
        }

        User user = userRepository.findByEmail(email).orElse(null);
        
        if (user == null) {
           user=new User();
           user.setUsername(email);
           user.setEmail(email);
           
           String randomPassword=UUID.randomUUID().toString();
           user.setPassword(passwordEncoder.encode(randomPassword));
           user.setRole("ROLE_USER");
           user=userRepository.save(user);
           
        	
      
        }
        
        String accessToken =
                jwtService.generateToken(user.getUsername());

        String refreshToken =
                refreshTokenService.createRefreshToken(user);

        LoginResponse loginResponse =
                new LoginResponse(accessToken, "Bearer", refreshToken);

        request.getSession().invalidate();

        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("application/json");

        jsonMapper.writeValue(
                response.getWriter(),
                loginResponse
        );
    }
}
