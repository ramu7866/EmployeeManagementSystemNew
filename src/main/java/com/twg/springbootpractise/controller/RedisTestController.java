
package com.twg.springbootpractise.controller;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/redis")
public class RedisTestController {

    private final RedisTemplate<String,String> redisTemplate;

    public RedisTestController(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @GetMapping("/test")
    public String testRedis() {

        redisTemplate.opsForValue().set("username", "Ramu");

        return (String) redisTemplate.opsForValue().get("username");
    }
}
