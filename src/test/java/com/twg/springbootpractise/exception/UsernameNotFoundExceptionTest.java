package com.twg.springbootpractise.exception;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class UsernameNotFoundExceptionTest {

    @Test
    void testDefaultConstructor() {

        usernameNotFoundException exception =
                new usernameNotFoundException();

        assertNotNull(exception);
        assertNull(exception.getMessage());
    }

    @Test
    void testMessageConstructor() {

        usernameNotFoundException exception =
                new usernameNotFoundException("User not found");

        assertEquals("User not found", exception.getMessage());
    }
}