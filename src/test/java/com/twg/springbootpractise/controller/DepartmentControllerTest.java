package com.twg.springbootpractise.controller;


import com.twg.springbootpractise.security.JwtService;
import org.springframework.cache.CacheManager;
import com.twg.springbootpractise.service.CustomUserDetailsService;

import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.twg.springbootpractise.dto.DepartmentResponseDTO;
import com.twg.springbootpractise.entity.Department;
import com.twg.springbootpractise.exception.DepartmentNotFoundException;
import com.twg.springbootpractise.service.DepartmentService;
import com.twg.springbootpractise.security.AccessTokenBlacklistService;
import static org.mockito.ArgumentMatchers.any;


import com.twg.springbootpractise.controller.DepartmentController;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import org.springframework.http.MediaType;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;


@WebMvcTest(
	    controllers = DepartmentController.class,
	    excludeAutoConfiguration = {
	        org.springframework.boot.security.oauth2.client.autoconfigure.servlet.OAuth2ClientWebSecurityAutoConfiguration.class
	    }
	)
public class DepartmentControllerTest {

	@Autowired
	private MockMvc mockMvc;
	
	@MockitoBean
	private DepartmentService departmentService;
	
	@MockitoBean
	private JwtService jwtService;
	
	@MockitoBean
	private CustomUserDetailsService customUserDetailsService;
	
	@MockitoBean
	private AccessTokenBlacklistService accessTokenBlacklistService;
	
	@MockitoBean
	private CacheManager cacheManager;
	
	
	@Test
	void testGetDepartementById() throws Exception {

	    DepartmentResponseDTO dto =
	            new DepartmentResponseDTO(2L, "HR", List.of());

	    when(departmentService.getDepartmentWithEmployees(2L))
	            .thenReturn(dto);

	    mockMvc.perform(get("/departments/2"))
	            .andExpect(status().isOk())
	            .andExpect(jsonPath("$.id").value(2))
	            .andExpect(jsonPath("$.name").value("HR"))
	            .andExpect(jsonPath("$.employees").isArray())
	            .andExpect(jsonPath("$.employees.length()").value(0));

	    verify(departmentService).getDepartmentWithEmployees(2L);
	}
	

	@Test
	void testCreateDepartment() throws Exception {

	    Department department = new Department();
	    department.setId(3L);
	    department.setName("Testing");

	    when(departmentService.createDepartment(any(Department.class)))
	            .thenReturn(department);

	    mockMvc.perform(post("/departments")
	            .contentType(MediaType.APPLICATION_JSON)
	            .content("""
	                    {
	                        "name": "Testing"
	                    }
	                    """))
	            .andExpect(status().isOk())
	            .andExpect(jsonPath("$.id").value(3))
	            .andExpect(jsonPath("$.name").value("Testing"));

	    verify(departmentService).createDepartment(
	            argThat(d -> d.getName().equals("Testing"))
	    );
	}

	@Test
	void testDepartmentNotFound() throws Exception {

	    when(departmentService.getDepartmentWithEmployees(999L))
	            .thenThrow(new DepartmentNotFoundException(
	                    "Department not found"));

	    mockMvc.perform(get("/departments/999"))
	            .andExpect(status().isNotFound())
	            .andExpect(jsonPath("$.error")
	                    .value("Department not found"));

	    verify(departmentService).getDepartmentWithEmployees(999L);
	}

	@Test
	void testGetAllDepartments() throws Exception {

	    Department dept1 = new Department();
	    dept1.setId(1L);
	    dept1.setName("IT");

	    Department dept2 = new Department();
	    dept2.setId(2L);
	    dept2.setName("HR");

	    when(departmentService.getAllDepartments())
	            .thenReturn(List.of(dept1, dept2));

	    mockMvc.perform(get("/departments"))
	            .andExpect(status().isOk())
	            .andExpect(jsonPath("$.length()").value(2))
	            .andExpect(jsonPath("$[0].id").value(1))
	            .andExpect(jsonPath("$[0].name").value("IT"))
	            .andExpect(jsonPath("$[1].id").value(2))
	            .andExpect(jsonPath("$[1].name").value("HR"));

	    verify(departmentService).getAllDepartments();
	}

	@Test
	void testDeleteDepartment() throws Exception {

	    mockMvc.perform(
	            org.springframework.test.web.servlet.request.MockMvcRequestBuilders
	                    .delete("/departments/2"))
	            .andExpect(status().isOk())
	            .andExpect(content().string("department deleted succesffully"));

	    verify(departmentService).deleteDepartment(2L);
	}
	
	
	
	
	

}
