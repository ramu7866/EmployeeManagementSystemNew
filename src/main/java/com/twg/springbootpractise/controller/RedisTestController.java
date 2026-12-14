
package com.twg.springbootpractise.controller;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/redis")
@SecurityRequirement(name = "bearerAuth")
public class RedisTestController {

    private final RedisTemplate<String, String> redisTemplate;

    public RedisTestController(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @GetMapping("/test")
    public String testRedis() {

        redisTemplate.opsForValue().set("username", "Ramu");

        return redisTemplate.opsForValue().get("username");
    }
}
