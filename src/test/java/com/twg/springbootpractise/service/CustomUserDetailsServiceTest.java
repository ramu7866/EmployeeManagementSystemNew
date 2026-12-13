package com.twg.springbootpractise.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.Collection;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.twg.springbootpractise.entity.User;
import com.twg.springbootpractise.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService service;
    
    
    @Test
    void testLoadAdminUser() {

        User user = new User();
        user.setUsername("admin");
        user.setPassword("encoded-password");
        user.setRole("ROLE_ADMIN");

        when(userRepository.findByUsername("admin"))
                .thenReturn(Optional.of(user));

        UserDetails result = service.loadUserByUsername("admin");

        assertEquals("admin", result.getUsername());
        assertEquals("encoded-password", result.getPassword());

        assertTrue(hasAuthority(result, "ROLE_ADMIN"));
        assertTrue(hasAuthority(result, "CREATE_EMPLOYEE"));
        assertTrue(hasAuthority(result, "UPDATE_EMPLOYEE"));
        assertTrue(hasAuthority(result, "DELETE_EMPLOYEE"));
        assertTrue(hasAuthority(result, "VIEW_EMPLOYEE"));
    }

    private boolean hasAuthority(UserDetails user, String authority) {
        return user.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(authority));
    }
    
    @Test
    void testLoadNormalUser() {

        User user = new User();
        user.setUsername("user");
        user.setPassword("encoded-password");
        user.setRole("ROLE_USER");

        when(userRepository.findByUsername("user"))
                .thenReturn(Optional.of(user));

        UserDetails result = service.loadUserByUsername("user");

        assertEquals("user", result.getUsername());

        assertTrue(hasAuthority(result, "ROLE_USER"));
        assertTrue(hasAuthority(result, "VIEW_EMPLOYEE"));

        assertFalse(hasAuthority(result, "CREATE_EMPLOYEE"));
        assertFalse(hasAuthority(result, "UPDATE_EMPLOYEE"));
        assertFalse(hasAuthority(result, "DELETE_EMPLOYEE"));
    }
    
    @Test
    void testUserNotFound() {

        when(userRepository.findByUsername("unknown"))
                .thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> service.loadUserByUsername("unknown"));
    }
    
    @Test
    void testLoadUserWithUnknownRole() {

        User user = new User();
        user.setUsername("unknownRoleUser");
        user.setPassword("encoded-password");
        user.setRole("ROLE_MANAGER");

        when(userRepository.findByUsername("unknownRoleUser"))
                .thenReturn(Optional.of(user));

        UserDetails result =
                service.loadUserByUsername("unknownRoleUser");

        assertEquals("unknownRoleUser", result.getUsername());

        assertTrue(hasAuthority(result, "ROLE_MANAGER"));

        assertFalse(hasAuthority(result, "VIEW_EMPLOYEE"));
        assertFalse(hasAuthority(result, "CREATE_EMPLOYEE"));
    }
    
    
    
}