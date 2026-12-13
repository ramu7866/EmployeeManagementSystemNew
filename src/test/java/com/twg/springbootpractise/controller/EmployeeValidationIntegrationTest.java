
package com.twg.springbootpractise.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class EmployeeValidationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    // Test 1: Empty name during creation
    @Test
    void testCreateEmployeeWithEmptyName() throws Exception {

        mockMvc.perform(post("/employees")
        		.with(user("testuser").authorities(
        			    new SimpleGrantedAuthority("CREATE_EMPLOYEE"),
        			    new SimpleGrantedAuthority("UPDATE_EMPLOYEE")
        			))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "",
                        "email": "test@gmail.com",
                        "salary": 50000,
                        "departmentId": 1
                    }
                    """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Name is required"));
    }

    // Test 2: Invalid email during creation
    @Test
    void testCreateEmployeeWithInvalidEmail() throws Exception {

        mockMvc.perform(post("/employees")
        		.with(user("testuser").authorities(
        			    new SimpleGrantedAuthority("CREATE_EMPLOYEE"),
        			    new SimpleGrantedAuthority("UPDATE_EMPLOYEE")
        			))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Ravi",
                        "email": "invalid-email",
                        "salary": 50000,
                        "departmentId": 1
                    }
                    """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Email format is invalid"));
    }

    // Test 3: Empty email during creation
    @Test
    void testCreateEmployeeWithEmptyEmail() throws Exception {

        mockMvc.perform(post("/employees")
        		.with(user("testuser").authorities(
        			    new SimpleGrantedAuthority("CREATE_EMPLOYEE"),
        			    new SimpleGrantedAuthority("UPDATE_EMPLOYEE")
        			))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Ravi",
                        "email": "",
                        "salary": 50000,
                        "departmentId": 1
                    }
                    """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Email is required"));
    }

    // Test 4: Zero salary during creation
    @Test
    void testCreateEmployeeWithZeroSalary() throws Exception {

        mockMvc.perform(post("/employees")
        		.with(user("testuser").authorities(
        			    new SimpleGrantedAuthority("CREATE_EMPLOYEE"),
        			    new SimpleGrantedAuthority("UPDATE_EMPLOYEE")
        			))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Ravi",
                        "email": "ravi@gmail.com",
                        "salary": 0,
                        "departmentId": 1
                    }
                    """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    // Test 5: Invalid email during update
    @Test
    void testUpdateEmployeeWithInvalidEmail() throws Exception {

        mockMvc.perform(put("/employees/1")
        		.with(user("testuser").authorities(
        			    new SimpleGrantedAuthority("CREATE_EMPLOYEE"),
        			    new SimpleGrantedAuthority("UPDATE_EMPLOYEE")
        			))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Ravi",
                        "email": "wrong-email",
                        "salary": 50000,
                        "departmentId": 1
                    }
                    """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Email format is invalid"));
    }

    // Test 6: Negative salary during creation
    @Test
    void testCreateEmployeeWithNegativeSalary() throws Exception {

        mockMvc.perform(post("/employees")
        		.with(user("testuser").authorities(
        			    new SimpleGrantedAuthority("CREATE_EMPLOYEE"),
        			    new SimpleGrantedAuthority("UPDATE_EMPLOYEE")
        			))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Ravi",
                        "email": "ravi@gmail.com",
                        "salary": -1000,
                        "departmentId": 1
                    }
                    """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Salary must be positive"));
    }

    // Test 7: Null name during creation
    @Test
    void testCreateEmployeeWithNullName() throws Exception {

        mockMvc.perform(post("/employees")
        		.with(user("testuser").authorities(
        			    new SimpleGrantedAuthority("CREATE_EMPLOYEE"),
        			    new SimpleGrantedAuthority("UPDATE_EMPLOYEE")
        			))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": null,
                        "email": "ravi@gmail.com",
                        "salary": 50000,
                        "departmentId": 1
                    }
                    """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Name is required"));
    }

    // Test 8: Empty name during update
    @Test
    void testUpdateEmployeeWithEmptyName() throws Exception {

        mockMvc.perform(put("/employees/1")
        		.with(user("testuser").authorities(
        			    new SimpleGrantedAuthority("CREATE_EMPLOYEE"),
        			    new SimpleGrantedAuthority("UPDATE_EMPLOYEE")
        			))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "",
                        "email": "ravi@gmail.com",
                        "salary": 50000,
                        "departmentId": 1
                    }
                    """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Name is required"));
    }

    // Test 9: Multiple invalid fields
    @Test
    void testUpdateEmployeeWithInvalidNameAndEmail() throws Exception {

        mockMvc.perform(put("/employees/1")
        		.with(user("testuser").authorities(
        			    new SimpleGrantedAuthority("CREATE_EMPLOYEE"),
        			    new SimpleGrantedAuthority("UPDATE_EMPLOYEE")
        			))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "",
                        "email": "invalid-email",
                        "salary": 50000,
                        "departmentId": 1
                    }
                    """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }

    // Test 10: Null email during creation
    @Test
    void testCreateEmployeeWithNullEmail() throws Exception {

        mockMvc.perform(post("/employees")
        		.with(user("testuser").authorities(
        			    new SimpleGrantedAuthority("CREATE_EMPLOYEE"),
        			    new SimpleGrantedAuthority("UPDATE_EMPLOYEE")
        			))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Ravi",
                        "email": null,
                        "salary": 50000,
                        "departmentId": 1
                    }
                    """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Email is required"));
    }

    // Test 11: Negative salary during update
    @Test
    void testUpdateEmployeeWithNegativeSalary() throws Exception {

        mockMvc.perform(put("/employees/1")
        		.with(user("testuser").authorities(
        			    new SimpleGrantedAuthority("CREATE_EMPLOYEE"),
        			    new SimpleGrantedAuthority("UPDATE_EMPLOYEE")
        			))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "name": "Ravi",
                        "email": "ravi@gmail.com",
                        "salary": -1000,
                        "departmentId": 1
                    }
                    """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Salary must be positive"));
    }
    @Test
    void testCreateEmployeeWithNonExistingDepartmentId() throws Exception {

        mockMvc.perform(post("/employees")
        		.with(user("testuser").authorities(
        			    new SimpleGrantedAuthority("CREATE_EMPLOYEE"),
        			    new SimpleGrantedAuthority("UPDATE_EMPLOYEE")
        			))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "name": "Test Employee",
                            "email": "test@example.com",
                            "salary": 40000,
                            "departmentId": 999
                        }
                        """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error")
                	    .value("Department not found with ID: 999"));
    }
}
