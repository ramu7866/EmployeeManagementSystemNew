package com.twg.springbootpractise.controller;

import java.util.List;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.Parameter;

import com.twg.springbootpractise.dto.DepartmentResponseDTO;
import com.twg.springbootpractise.entity.Department;
import com.twg.springbootpractise.service.DepartmentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/departments")
@SecurityRequirement(name = "bearerAuth")
public class DepartmentController {

    
	private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    // Create Department
    
    
    @Operation(
    	    summary = "Create new department",
    	    description = "Creates a new department and saves it in the database"
    	)
    	@ApiResponses(value = {
    	    @ApiResponse(
    	        responseCode = "200",
    	        description = "Department created successfully"
    	    ),
    	    @ApiResponse(
    	        responseCode = "400",
    	        description = "Invalid department data"
    	    ),
    	    @ApiResponse(
    	        responseCode = "401",
    	        description = "Unauthorized - JWT token is missing or invalid"
    	    ),
    	    @ApiResponse(
    	        responseCode = "403",
    	        description = "Forbidden - Insufficient permissions"
    	    )
    	})
    	@PostMapping
    	public Department createDepartment(
    	        @Valid @RequestBody Department department) {

    	    return departmentService.createDepartment(department);
    	}
    // Get All Departments
    @Operation(
    	    summary = "Get all departments",
    	    description = "Retrieves all departments from the database"
    	)
    	@ApiResponses(value = {
    	    @ApiResponse(responseCode = "200", description = "Departments retrieved successfully"),
    	    @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token is missing or invalid"),
    	    @ApiResponse(responseCode = "403", description = "Forbidden - Insufficient permissions")
    	})
    	@GetMapping
    	public List<Department> getAllDepartments() {
    	    return departmentService.getAllDepartments();
    	}
    

    // Get Department By ID
    @Operation(
    	    summary = "Get department by ID",
    	    description = "Retrieves department details along with its employees using department ID"
    	)
    	@ApiResponses(value = {
    	    @ApiResponse(responseCode = "200", description = "Department retrieved successfully"),
    	    @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token is missing or invalid"),
    	    @ApiResponse(responseCode = "403", description = "Forbidden - Insufficient permissions"),
    	    @ApiResponse(responseCode = "404", description = "Department not found")
    	})
    @GetMapping("/{id}")
    public DepartmentResponseDTO getDepartmentById(
    		 @Parameter(description = "Department ID", example = "1") @PathVariable Long id) {

        return departmentService.getDepartmentWithEmployees(id);
                
    }
    
    @Operation(
    	    summary = "Delete department by ID",
    	    description = "Deletes a department from the database using department ID"
    	)
    	@ApiResponses(value = {
    	    @ApiResponse(responseCode = "200", description = "Department deleted successfully"),
    	    @ApiResponse(responseCode = "401", description = "Unauthorized"),
    	    @ApiResponse(responseCode = "403", description = "Forbidden"),
    	    @ApiResponse(responseCode = "404", description = "Department not found")
    	})
    	@DeleteMapping("/{id}")
    	public String deleteDepartment(
    	        @Parameter(description = "Department ID", example = "1")
    	        @PathVariable Long id) {

    	    departmentService.deleteDepartment(id);
    	    return "department deleted successfully";
    	}
    

    
    
    
    
}