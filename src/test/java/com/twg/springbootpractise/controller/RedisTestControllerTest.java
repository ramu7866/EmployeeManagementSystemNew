
package com.twg.springbootpractise.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

@ExtendWith(MockitoExtension.class)
class RedisTestControllerTest {

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private RedisTestController redisTestController;

    @Test
    void testRedisSaveAndGetUsername() {

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("username")).thenReturn("Ramu");

        String result = redisTestController.testRedis();

        assertEquals("Ramu", result);

        verify(valueOperations).set("username", "Ramu");
        verify(valueOperations).get("username");
    }

    @Test
    void testRedisReturnsNullWhenUsernameNotFound() {

        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("username")).thenReturn(null);

        String result = redisTestController.testRedis();

        assertNull(result);

        verify(valueOperations).set("username", "Ramu");
        verify(valueOperations).get("username");
    }
}
