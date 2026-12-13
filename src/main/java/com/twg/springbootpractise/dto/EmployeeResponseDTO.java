package com.twg.springbootpractise.dto;

public class EmployeeResponseDTO {

    private Long id;
    private String name;
    private String email;
    private double salary;

    // Constructor
    public EmployeeResponseDTO(
            Long id,
            String name,
            String email,
            double salary,
            Long departmentId,
            String departmentName) {

        this.id = id;
        this.name = name;
        this.email = email;
        this.salary = salary;
        this.departmentId=departmentId;
        this.departmentName=departmentName;
        
    }
    private Long departmentId;
    private String departmentName;

    // Getters
    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public double getSalary() {
        return salary;
    }

	public Long getDepartmentId() {
		return departmentId;
	}

	public void setDepartmentId(Long departmentId) {
		this.departmentId = departmentId;
	}

	public String getDepartmentName() {
		return departmentName;
	}

	public void setDepartmentName(String departmentName) {
		this.departmentName = departmentName;
	}
}