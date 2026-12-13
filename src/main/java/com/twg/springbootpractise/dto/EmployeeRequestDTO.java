package com.twg.springbootpractise.dto;

import jakarta.validation.constraints.Email;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import io.swagger.v3.oas.annotations.media.Schema;

@Data
@Schema(description = "Request object for creating or updating an employee")
public class EmployeeRequestDTO {
    
	 @Schema(
		        description = "Employee full name",
		        example = "Ravi Kumar",
		        requiredMode = Schema.RequiredMode.REQUIRED
		    )
    @NotBlank(message = "Name is required")
    private String name;
   
	 @Schema(
		        description = "Employee email address",
		        example = "ramu@gmail.com",
		        requiredMode = Schema.RequiredMode.REQUIRED
		    )
    @NotBlank(message = "Email is required")
    @Email(message = "Email format is invalid")
    private String email;

    
	 @Schema(
		        description = "Employee salary",
		        example = "45000",
		        requiredMode = Schema.RequiredMode.REQUIRED
		    )
	 @Positive(message = "Salary must be positive")
    private double salary;

    // Getters
    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public double getSalary() {
        return salary;
    }

    // Setters
    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }
    
    
    @Schema(
    	    description = "Department ID assigned to employee",
    	    example = "2",
    	    type = "integer",
    	    format = "int64",
    	    requiredMode = Schema.RequiredMode.REQUIRED
    	)
    	@NotNull(message = "Department ID is required")
    private Long departmentId;

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }
    
    

	
}