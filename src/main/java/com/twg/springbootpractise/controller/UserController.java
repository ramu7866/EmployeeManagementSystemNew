package com.twg.springbootpractise.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
//import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

@RestController
@RequestMapping("/users")
public class UserController {

	

@GetMapping("/profile")
public Map<String, Object> getProfile(
        @AuthenticationPrincipal UserDetails userDetails) {

    return Map.of(
        "username", userDetails.getUsername(),
        "authorities", userDetails.getAuthorities()
        
    );
}


}
