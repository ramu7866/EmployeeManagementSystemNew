package com.twg.springbootpractise.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityAccessDeniedIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testAccessDeniedHandler() throws Exception {

        mockMvc.perform(
                get("/test/admin")
                .with(user("testuser").authorities(
                        new org.springframework.security.core.authority.SimpleGrantedAuthority("USER")
                ))
        )
        .andExpect(status().isForbidden());
    }
}