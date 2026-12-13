package com.twg.springbootpractise.service;

import java.util.List;
import java.util.stream.Collectors;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.twg.springbootpractise.entity.Department;
import com.twg.springbootpractise.repository.DepartmentRepository;
import com.twg.springbootpractise.dto.DepartmentResponseDTO;
import com.twg.springbootpractise.dto.EmployeeSummaryDTO;
import com.twg.springbootpractise.exception.DepartmentHasEmployeesException;
import com.twg.springbootpractise.exception.DepartmentNotFoundException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    
    private static final Logger log =
            LoggerFactory.getLogger(DepartmentService.class);

    public DepartmentService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    public Department createDepartment(Department department) {
        return departmentRepository.save(department);
    }

    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    public Department getDepartmentById(Long id) {

        log.info("Fetching department with ID: {}", id);

        Department department = departmentRepository.findById(id)
            .orElseThrow(() ->
                new DepartmentNotFoundException(
                    "Department not found with ID: " + id
                )
            );

        log.info("Department found: {}", department.getName());

        return department;
    }
    
    @Transactional(readOnly=true)
    public DepartmentResponseDTO getDepartmentWithEmployees(Long id) {
    	log.info("Fetching department with ID: {}", id);
    	log.debug("Debugging department ID: {}", id);

    
    	
    	Department department=departmentRepository.findById(id)
    			
    			.orElseThrow(() ->
    		    new DepartmentNotFoundException(
    		        "Department is not found with id " + id
    		    ));
    	log.info("Department found: {}", department.getName());
    	List<EmployeeSummaryDTO>employeeDTOS=department.getEmployees()
    			.stream()
    			.map(employee -> new EmployeeSummaryDTO(
    					employee.getId(),
    					employee.getName()
    					))
    			.collect(Collectors.toList());
    	
    	return new DepartmentResponseDTO(
    			department.getId(),
    			department.getName(),
    			employeeDTOS
    			
    			);
    	
    			

    }

	public void deleteDepartment(Long id) {
		log.info("Deleting department with ID: {}", id);
		Department department=departmentRepository.findById(id)
				.orElseThrow(() -> new DepartmentNotFoundException(
					    "Department is not found with id " + id
					));
		
		
		if(!department.getEmployees().isEmpty()) {
			throw new DepartmentHasEmployeesException(
				    "Cannot delete department because employees are assigned to it"
				);
		}
		departmentRepository.delete(department);
		log.info("Department deleted successfully. ID: {}", id);
		
	}
}
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
