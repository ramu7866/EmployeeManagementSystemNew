
package com.twg.springbootpractise.entity;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class UserTest {

    @Test
    void testUserGettersAndSetters() {

        User user = new User();

        user.setId(1L);
        user.setUsername("testuser");
        user.setPassword("encodedPassword");
        user.setRole("ROLE_ADMIN");
        user.setEmail("test@gmail.com");

        assertEquals(1L, user.getId());
        assertEquals("testuser", user.getUsername());
        assertEquals("encodedPassword", user.getPassword());
        assertEquals("ROLE_ADMIN", user.getRole());
        assertEquals("test@gmail.com", user.getEmail());
    }

    @Test
    void testDefaultConstructor() {

        User user = new User();

        assertNotNull(user);
        assertNull(user.getId());
        assertNull(user.getUsername());
        assertNull(user.getPassword());
        assertNull(user.getRole());
        assertNull(user.getEmail());
    }
}
