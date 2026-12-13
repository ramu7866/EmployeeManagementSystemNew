package com.twg.springbootpractise.controller;


import com.twg.springbootpractise.dto.EmployeeRequestDTO;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.twg.springbootpractise.dto.EmployeeResponseDTO;
import com.twg.springbootpractise.service.EmployeeService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.Parameter;


import java.util.List;

@RestController
@RequestMapping("/employees")
@SecurityRequirement(name = "bearerAuth")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // Create employee
    
    @Operation(
    	    summary = "Create new employee",
    	    description = "Creates a new employee and saves the details in the database"
    	)
    
    @ApiResponses(value = {
    	    @ApiResponse(
    	        responseCode = "201",
    	        description = "Employee created successfully"
    	    ),
    	    @ApiResponse(
    	        responseCode = "400",
    	        description = "Invalid employee request data"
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
    public ResponseEntity<EmployeeResponseDTO> createEmployee(
            @Valid @RequestBody EmployeeRequestDTO dto) {

        EmployeeResponseDTO response =
                employeeService.createEmployee(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all employees

@Operation(
    summary = "Get all employees",
    description = "Retrieves all employees from the database"
)
@ApiResponses(value = {
    @ApiResponse(
        responseCode = "200",
        description = "Employees retrieved successfully"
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
@GetMapping
public ResponseEntity<List<EmployeeResponseDTO>> getAllEmployees() {
    return ResponseEntity.ok(employeeService.getAllEmployees());
}


    // Get employee by ID
   
    @Operation(
    	    summary = "Get employee by ID",
    	    description = "Retrieves an employee using the employee ID"
    	)
    @ApiResponses(value = {
    	    @ApiResponse(
    	        responseCode = "200",
    	        description = "Employee retrieved successfully"
    	    ),
    	    @ApiResponse(
    	        responseCode = "401",
    	        description = "Unauthorized - JWT token is missing or invalid"
    	    ),
    	    @ApiResponse(
    	        responseCode = "403",
    	        description = "Forbidden - Insufficient permissions"
    	    ),
    	    @ApiResponse(
    	        responseCode = "404",
    	        description = "Employee not found"
    	    )
    	})
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponseDTO> getEmployeeById(
    		@Parameter(
    			    description = "Unique employee ID",
    			    example = "2",
    			    required = true
    			)
    			
            @PathVariable Long id) {

        return ResponseEntity.ok(employeeService.getEmployeeById(id));
    }

    // Full update
    @Operation(
    	    summary = "Update employee",
    	    description = "Updates an existing employee using employee ID"
    	)
    @ApiResponses(value = {
    	    @ApiResponse(
    	        responseCode = "200",
    	        description = "Employee updated successfully"
    	    ),
    	    @ApiResponse(
    	        responseCode = "400",
    	        description = "Invalid employee data"
    	    ),
    	    @ApiResponse(
    	        responseCode = "401",
    	        description = "Unauthorized - JWT token is missing or invalid"
    	    ),
    	    @ApiResponse(
    	        responseCode = "403",
    	        description = "Forbidden - Insufficient permissions"
    	    ),
    	    @ApiResponse(
    	        responseCode = "404",
    	        description = "Employee or department not found"
    	    )
    	})
    @PutMapping("/{id}")
    public ResponseEntity<EmployeeResponseDTO> updateEmployee(
    		@Parameter(
    			    description = "ID of the employee to update",
    			    example = "2",
    			    required = true
    			)
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequestDTO dto) {

        return ResponseEntity.ok(
                employeeService.updateEmployee(id, dto)
        );
    }

    // Delete employee
    @DeleteMapping("/{id}")
    @Operation(
    	    summary = "Delete employee",
    	    description = "Deletes an employee using employee ID"
    	)
    @ApiResponses(value = {
    	    @ApiResponse(
    	        responseCode = "204",
    	        description = "Employee deleted successfully"
    	    ),
    	    @ApiResponse(
    	        responseCode = "401",
    	        description = "Unauthorized - JWT token is missing or invalid"
    	    ),
    	    @ApiResponse(
    	        responseCode = "403",
    	        description = "Forbidden - Insufficient permissions"
    	    ),
    	    @ApiResponse(
    	        responseCode = "404",
    	        description = "Employee not found"
    	    )
    	})
    public ResponseEntity<Void> deleteEmployee(
    		@Parameter(
    			    description = "ID of the employee to delete",
    			    example = "2",
    			    required = true
    			)
            @PathVariable Long id) {

        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }

    // Pagination and sorting
    @Operation(
    	    summary = "Get employees with pagination and sorting",
    	    description = "Retrieves employees page by page with sorting support"
    	)
    @GetMapping("/page")
    public ResponseEntity<Page<EmployeeResponseDTO>> getEmployees(
    	    @Parameter(description = "Page number (starts from 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Number of employees per page", example = "10")
            @RequestParam(defaultValue = "10") int size,

            @Parameter(description = "Field name used for sorting", example = "id")
            @RequestParam(defaultValue = "id") String sortBy,

            @Parameter(description = "Sorting direction: asc or desc", example = "asc")
            @RequestParam(defaultValue = "asc") String direction) {


        return ResponseEntity.ok(
                employeeService.getEmployees(page, size, sortBy, direction)
        );
    }

    // Search by name
    @Operation(
    	    summary = "Search employees by name",
    	    description = "Searches employees using their name"
    	)
    @GetMapping("/search")
    public ResponseEntity<List<EmployeeResponseDTO>> searchByName(
    		 @Parameter(
    		            description = "Employee name to search",
    		            example = "Ramu",
    		            required = true
    		        )
    		        @RequestParam String name) {


        return ResponseEntity.ok(employeeService.searchByName(name));
    }

    // Filter by salary
    @Operation(
    	    summary = "Filter employees by salary",
    	    description = "Retrieves employees whose salary is greater than the given amount"
    	)
    	@ApiResponses(value = {
    	    @ApiResponse(
    	        responseCode = "200",
    	        description = "Employees filtered by salary successfully"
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
    	@GetMapping("/filter")
    	public ResponseEntity<List<EmployeeResponseDTO>> filterBySalary(
    	        @Parameter(
    	            description = "Minimum salary to filter employees",
    	            example = "30000",
    	            required = true
    	        )
    	        @RequestParam double salary) {

    	    return ResponseEntity.ok(employeeService.filterBySalary(salary));
    	}
}
