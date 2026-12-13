
package com.twg.springbootpractise.controller;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

class UserControllerTest {

    private final UserController userController = new UserController();

    @Test
    void testGetProfileSuccess() {

        UserDetails userDetails = new User(
                "testuser",
                "password",
                List.of(
                    new SimpleGrantedAuthority("ROLE_USER"),
                    new SimpleGrantedAuthority("VIEW_EMPLOYEE")
                )
        );

        Map<String, Object> profile =
                userController.getProfile(userDetails);

        assertNotNull(profile);
        assertEquals("testuser", profile.get("username"));
        assertEquals(userDetails.getAuthorities(), profile.get("authorities"));
    }

    @Test
    void testProfileContainsUsername() {

        UserDetails userDetails = new User(
                "ramu",
                "password",
                List.of()
        );

        Map<String, Object> profile =
                userController.getProfile(userDetails);

        assertTrue(profile.containsKey("username"));
        assertEquals("ramu", profile.get("username"));
    }

    @Test
    void testProfileContainsAuthorities() {

        Collection<SimpleGrantedAuthority> authorities = List.of(
                new SimpleGrantedAuthority("ROLE_ADMIN"),
                new SimpleGrantedAuthority("CREATE_EMPLOYEE")
        );

        UserDetails userDetails = new User(
                "admin",
                "password",
                authorities
        );

        Map<String, Object> profile =
                userController.getProfile(userDetails);

        assertTrue(profile.containsKey("authorities"));
        assertTrue(((Collection<?>) profile.get("authorities"))
                .containsAll(authorities));
    }
}
