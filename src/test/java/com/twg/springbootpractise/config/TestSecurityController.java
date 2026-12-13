package com.twg.springbootpractise.config;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
class TestSecurityController {

    @GetMapping("/test/admin")
    @PreAuthorize("hasAuthority('ADMIN_ONLY')")
    public String adminEndpoint() {
        return "Admin access granted";
    }
}