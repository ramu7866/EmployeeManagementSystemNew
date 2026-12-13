package com.twg.springbootpractise.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.twg.springbootpractise.repository.UserRepository;
import com.twg.springbootpractise.entity.User;
import com.twg.springbootpractise.dto.LoginResponse;

import tools.jackson.databind.json.JsonMapper;

@ExtendWith(MockitoExtension.class)
class GoogleOAuth2SuccessHandlerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtService jwtService;

    @Mock
    private RefreshTokenService refreshTokenService;

    @Mock
    private JsonMapper jsonMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private Authentication authentication;

    @Mock
    private OAuth2User googleUser;

    @InjectMocks
    private GoogleOAuth2SuccessHandler handler;

    @Test
    void testUnverifiedGoogleEmail() throws Exception {

        when(authentication.getPrincipal()).thenReturn(googleUser);
        when(googleUser.getAttribute("email")).thenReturn("test@gmail.com");
        when(googleUser.getAttribute("email_verified")).thenReturn(false);

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.onAuthenticationSuccess(request, response, authentication);

        assertEquals(403, response.getStatus());

        verify(userRepository, never()).findByEmail(anyString());
        verify(jwtService, never()).generateToken(anyString());
    }
    
    @Test
    void testExistingUserGoogleLoginSuccess() throws Exception {

        User user = new User();
        user.setUsername("test@gmail.com");
        user.setEmail("test@gmail.com");
        user.setRole("ROLE_USER");

        when(authentication.getPrincipal()).thenReturn(googleUser);
        when(googleUser.getAttribute("email")).thenReturn("test@gmail.com");
        when(googleUser.getAttribute("email_verified")).thenReturn(true);

        when(userRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(user));

        when(jwtService.generateToken("test@gmail.com"))
                .thenReturn("access-token");

        when(refreshTokenService.createRefreshToken(user))
                .thenReturn("refresh-token");

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.onAuthenticationSuccess(request, response, authentication);

        assertEquals(200, response.getStatus());
        assertEquals("application/json", response.getContentType());

        verify(jwtService).generateToken("test@gmail.com");
        verify(refreshTokenService).createRefreshToken(user);
        verify(userRepository, never()).save(any(User.class));
        verify(jsonMapper).writeValue(any(java.io.Writer.class), any(LoginResponse.class));
    }
    
    
    
    @Test
    void testNewUserGoogleRegistration() throws Exception {

        User newUser = new User();
        newUser.setUsername("new@gmail.com");
        newUser.setEmail("new@gmail.com");
        newUser.setRole("ROLE_USER");

        when(authentication.getPrincipal()).thenReturn(googleUser);
        when(googleUser.getAttribute("email")).thenReturn("new@gmail.com");
        when(googleUser.getAttribute("email_verified")).thenReturn(true);

        when(userRepository.findByEmail("new@gmail.com"))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode(anyString()))
                .thenReturn("encoded-password");

        when(userRepository.save(any(User.class)))
                .thenReturn(newUser);

        when(jwtService.generateToken("new@gmail.com"))
                .thenReturn("access-token");

        when(refreshTokenService.createRefreshToken(newUser))
                .thenReturn("refresh-token");

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.onAuthenticationSuccess(request, response, authentication);

        assertEquals(200, response.getStatus());

        verify(passwordEncoder).encode(anyString());
        verify(userRepository).save(any(User.class));
        verify(jwtService).generateToken("new@gmail.com");
        verify(refreshTokenService).createRefreshToken(newUser);
    }
    
    @Test
    void testSessionInvalidatedAfterLogin() throws Exception {

        User user = new User();
        user.setUsername("test@gmail.com");
        user.setEmail("test@gmail.com");

        when(authentication.getPrincipal()).thenReturn(googleUser);
        when(googleUser.getAttribute("email")).thenReturn("test@gmail.com");
        when(googleUser.getAttribute("email_verified")).thenReturn(true);

        when(userRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(user));

        when(jwtService.generateToken("test@gmail.com"))
                .thenReturn("access-token");

        when(refreshTokenService.createRefreshToken(user))
                .thenReturn("refresh-token");

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        request.getSession();

        handler.onAuthenticationSuccess(request, response, authentication);

        assertNull(request.getSession(false));
        assertEquals(200, response.getStatus());
    }
    
    @Test
    void testJsonResponseWritten() throws Exception {

        User user = new User();
        user.setUsername("test@gmail.com");
        user.setEmail("test@gmail.com");

        when(authentication.getPrincipal()).thenReturn(googleUser);
        when(googleUser.getAttribute("email")).thenReturn("test@gmail.com");
        when(googleUser.getAttribute("email_verified")).thenReturn(true);

        when(userRepository.findByEmail("test@gmail.com"))
                .thenReturn(Optional.of(user));

        when(jwtService.generateToken("test@gmail.com"))
                .thenReturn("access-token");

        when(refreshTokenService.createRefreshToken(user))
                .thenReturn("refresh-token");

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.onAuthenticationSuccess(request, response, authentication);

        verify(jsonMapper).writeValue(
                any(java.io.Writer.class),
                any(LoginResponse.class)
        );

        assertEquals(200, response.getStatus());
    }
    
}