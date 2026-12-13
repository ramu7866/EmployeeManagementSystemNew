package com.twg.springbootpractise.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.web.cors.CorsConfigurationSource;

import org.springframework.web.cors.CorsConfiguration;

import com.twg.springbootpractise.security.JwtAuthenticationFilter;
import com.twg.springbootpractise.service.CustomUserDetailsService;

class SecurityConfigTest {

    private final SecurityConfig config = new SecurityConfig();

    @Test
    void testAuthenticationProvider() {

        CustomUserDetailsService userDetailsService =
                mock(CustomUserDetailsService.class);

        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

        AuthenticationProvider provider =
                config.authenticationProvider(
                        userDetailsService, passwordEncoder);

        assertNotNull(provider);
    }
    
    @Test
    void testAuthenticationManager() {

        AuthenticationProvider provider =
                mock(AuthenticationProvider.class);

        AuthenticationManager manager =
                config.authenticationManager(provider);

        assertNotNull(manager);
    }
    
    @Test
    void testJwtFilterRegistrationDisabled() {

        JwtAuthenticationFilter filter = mock(JwtAuthenticationFilter.class);

        FilterRegistrationBean<JwtAuthenticationFilter> registration =
                config.jwtFilterRegistration(filter);

        assertFalse(registration.isEnabled());
    }
    
    @Test
    void testCorsConfigurationSource() {

    	CorsConfigurationSource source = config.corsConfigurationSource();

        assertNotNull(source);

        CorsConfiguration cors = source.getCorsConfiguration(
                new MockHttpServletRequest("GET", "/employees")
        );

        assertNotNull(cors);

        assertTrue(cors.getAllowedOrigins().contains("http://localhost:3000"));
        assertTrue(cors.getAllowedMethods().contains("GET"));
        assertTrue(cors.getAllowedHeaders().contains("Authorization"));
    }
    
    
    
    
    
    
    
    
    
    
    
}