
package com.twg.springbootpractise.controller;

import org.junit.jupiter.api.Test;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(authorities = {"CREATE_EMPLOYEE", "VIEW_EMPLOYEE"})
class DepartmentValidationIntegrationTest {


    @Autowired
    private MockMvc mockMvc;

    @Test
    void testCreateDepartmentWithEmptyName() throws Exception {
    	System.out.println("Test is running with mock user");
    	mockMvc.perform(post("/departments")
    	        .with(user("testuser").authorities(
    	                new org.springframework.security.core.authority.SimpleGrantedAuthority("CREATE_EMPLOYEE")
    	        ))
    	        .contentType(MediaType.APPLICATION_JSON)
    	        .content("""
    	            {
    	                "name": ""
    	            }
    	            """))
    	        .andDo(print())
    	        .andExpect(status().isBadRequest())
    	        .andExpect(jsonPath("$.message")
    	                .value("Department name is required"));
    }

    @Test
    void testCreateDepartmentWithBlankName() throws Exception {
        mockMvc.perform(post("/departments")
        		.with(user("testuser").authorities(
        			    new SimpleGrantedAuthority("CREATE_EMPLOYEE")
        			))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "   "
                    }
                    """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Department name is required"));
    }

    @Test
    void testCreateDepartmentWithNullName() throws Exception {
        mockMvc.perform(post("/departments")
        		.with(user("testuser").authorities(
        			    new SimpleGrantedAuthority("CREATE_EMPLOYEE")
        			))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": null
                    }
                    """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Department name is required"));
    }
}
