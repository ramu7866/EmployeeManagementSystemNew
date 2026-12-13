
package com.twg.springbootpractise.security;

import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;


import com.twg.springbootpractise.service.CustomUserDetailsService;

import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockFilterChain;

import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private CustomUserDetailsService userDetailsService;

    @Mock
    private AccessTokenBlacklistService accessTokenBlacklistService;

    @InjectMocks
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @BeforeEach
    void setUp() {
        SecurityContextHolder.clearContext();
    }
    
    
    @Test
    void testMissingAuthorizationHeader() throws Exception {

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain filterChain = new MockFilterChain();

        jwtAuthenticationFilter.doFilterInternal(
                request, response, filterChain
        );

        verifyNoInteractions(jwtService);
        verifyNoInteractions(userDetailsService);
        verifyNoInteractions(accessTokenBlacklistService);

        assertEquals(200, response.getStatus());
    }
    
    @Test
    void testInvalidToken() throws Exception {

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer invalid.token");

        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain filterChain = new MockFilterChain();

        when(jwtService.extractUsername("invalid.token"))
                .thenThrow(new io.jsonwebtoken.MalformedJwtException("Invalid token"));

        jwtAuthenticationFilter.doFilterInternal(
                request, response, filterChain
        );

        assertEquals(401, response.getStatus());
        verify(jwtService).extractUsername("invalid.token");
    }
    
    
    @Test
    void testUsernameNotFound() throws Exception {

        String token = "valid.token";

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);

        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain filterChain = new MockFilterChain();

        when(jwtService.extractUsername(token)).thenReturn("unknown");
        when(jwtService.extractTokenId(token)).thenReturn("token-123");
        when(accessTokenBlacklistService.isBlacklisted("token-123"))
                .thenReturn(false);

        when(userDetailsService.loadUserByUsername("unknown"))
                .thenThrow(new org.springframework.security.core.userdetails.UsernameNotFoundException("User not found"));

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertEquals(401, response.getStatus());
    }
    
    
    @Test
    void testBlacklistedToken() throws Exception {

        String token = "valid.token";

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);

        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain filterChain = new MockFilterChain();

        when(jwtService.extractUsername(token)).thenReturn("admin");
        when(jwtService.extractTokenId(token)).thenReturn("token-123");
        when(accessTokenBlacklistService.isBlacklisted("token-123"))
                .thenReturn(true);

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertEquals(401, response.getStatus());

        verifyNoInteractions(userDetailsService);
    }
    
    @Test
    void testexpiredToken() throws Exception{
    	
    	String token="expired.token";
    	  MockHttpServletRequest request = new MockHttpServletRequest();
          request.addHeader("Authorization", "Bearer " + token);
          
          MockHttpServletResponse response = new MockHttpServletResponse();
          
          when(jwtService.extractUsername(token)).thenReturn("admin");
          when(jwtService.extractTokenId(token)).thenReturn("token-123");
          when(accessTokenBlacklistService.isBlacklisted("token-123"))
                  .thenReturn(false);
          
          
          when(userDetailsService.loadUserByUsername("admin"))
          .thenReturn(org.springframework.security.core.userdetails.User
                  .withUsername("admin")
                  .password("password")
                  .authorities("ROLE_ADMIN")
                  .build());
          
          when(jwtService.isTokenValid(token, "admin")).thenReturn(false);

          jwtAuthenticationFilter.doFilterInternal(
                  request, response, new MockFilterChain()
          );

          assertEquals(401, response.getStatus());
          
    	
    }
    
    @Test
    void testValidToken() throws Exception {

        String token = "valid.token";

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);

        MockHttpServletResponse response = new MockHttpServletResponse();

        var user = org.springframework.security.core.userdetails.User
                .withUsername("admin")
                .password("password")
                .authorities("ROLE_ADMIN")
                .build();

        when(jwtService.extractUsername(token)).thenReturn("admin");
        when(jwtService.extractTokenId(token)).thenReturn("token-123");
        when(accessTokenBlacklistService.isBlacklisted("token-123"))
                .thenReturn(false);
        when(userDetailsService.loadUserByUsername("admin")).thenReturn(user);
        when(jwtService.isTokenValid(token, "admin")).thenReturn(true);

        MockFilterChain filterChain = new MockFilterChain();

        jwtAuthenticationFilter.doFilterInternal(request, response, filterChain);

        assertEquals(200, response.getStatus());
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals("admin",
                SecurityContextHolder.getContext().getAuthentication().getName());
    }
    @Test
    void testAuthorizationHeaderWithoutBearer() throws Exception {

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Basic abc123");

        MockHttpServletResponse response = new MockHttpServletResponse();

        MockFilterChain filterChain = new MockFilterChain();

        jwtAuthenticationFilter.doFilterInternal(
                request, response, filterChain
        );

        verifyNoInteractions(jwtService);
        verifyNoInteractions(userDetailsService);
        verifyNoInteractions(accessTokenBlacklistService);

        assertEquals(200, response.getStatus());
    }
    
    @Test
    void testUsernameIsNull() throws Exception {

        String token = "valid.token";

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);

        MockHttpServletResponse response = new MockHttpServletResponse();

        when(jwtService.extractUsername(token)).thenReturn(null);

        jwtAuthenticationFilter.doFilterInternal(
                request, response, new MockFilterChain()
        );

        assertEquals(401, response.getStatus());

        verify(jwtService).extractUsername(token);

        verifyNoInteractions(userDetailsService);
        verifyNoInteractions(accessTokenBlacklistService);
    }
    
    @Test
    void testAlreadyAuthenticatedUser() throws Exception {

        String token = "valid.token";

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);

        MockHttpServletResponse response = new MockHttpServletResponse();

        when(jwtService.extractUsername(token)).thenReturn("admin");

        var existingAuthentication =
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        "existingUser",
                        null,
                        java.util.List.of(
                                new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_USER")
                        )
                );

        SecurityContextHolder.getContext()
                .setAuthentication(existingAuthentication);

        jwtAuthenticationFilter.doFilterInternal(
                request, response, new MockFilterChain()
        );

        assertEquals(200, response.getStatus());

        assertEquals(
                "existingUser",
                SecurityContextHolder.getContext().getAuthentication().getName()
        );

        verify(jwtService).extractUsername(token);

        verifyNoInteractions(userDetailsService);
        verifyNoInteractions(accessTokenBlacklistService);
    }
    
    @Test
    void testTokenValidationThrowsException() throws Exception {

        String token = "invalid.validation.token";

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + token);

        MockHttpServletResponse response = new MockHttpServletResponse();

        var user = org.springframework.security.core.userdetails.User
                .withUsername("admin")
                .password("password")
                .authorities("ROLE_ADMIN")
                .build();

        when(jwtService.extractUsername(token)).thenReturn("admin");
        when(jwtService.extractTokenId(token)).thenReturn("token-123");
        when(accessTokenBlacklistService.isBlacklisted("token-123"))
                .thenReturn(false);
        when(userDetailsService.loadUserByUsername("admin")).thenReturn(user);

        when(jwtService.isTokenValid(token, "admin"))
                .thenThrow(new io.jsonwebtoken.MalformedJwtException("Invalid token"));

        jwtAuthenticationFilter.doFilterInternal(
                request, response, new MockFilterChain()
        );

        assertEquals(401, response.getStatus());

        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }
    
    
    
    
    
    
    
       
}
