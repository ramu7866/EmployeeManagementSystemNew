
package com.twg.springbootpractise.service;

import com.twg.springbootpractise.dto.EmployeeRequestDTO;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.security.access.prepost.PreAuthorize;
import com.twg.springbootpractise.dto.EmployeeResponseDTO;
import com.twg.springbootpractise.entity.Employee;
import com.twg.springbootpractise.exception.DepartmentNotFoundException;
import com.twg.springbootpractise.exception.EmployeeNotFoundException;
import com.twg.springbootpractise.repository.EmployeeRepository;

import com.twg.springbootpractise.entity.Department;
import com.twg.springbootpractise.repository.DepartmentRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service

public class EmployeeService {

    private static final Logger logger =
            LoggerFactory.getLogger(EmployeeService.class);

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    public EmployeeService(
            EmployeeRepository employeeRepository,
            DepartmentRepository departmentRepository) {

        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }
    

    // Entity to Response DTO
    private EmployeeResponseDTO convertToDTO(Employee employee) {

        Department department = employee.getDepartment();

        return new EmployeeResponseDTO(
                employee.getId(),
                employee.getName(),
                employee.getEmail(),
                employee.getSalary(),
                department != null ? department.getId() : null,
                department != null ? department.getName() : null
        );
    }

    // Create
 // Create
    
    @PreAuthorize("hasAuthority('CREATE_EMPLOYEE')")
    public EmployeeResponseDTO createEmployee(EmployeeRequestDTO dto) {

        logger.info("Employee creation started");
        logger.info("Department ID received from request: {}",
                dto.getDepartmentId());

        // Find department using department ID
        Department department = departmentRepository
                .findById(dto.getDepartmentId())
                .orElseThrow(() -> new DepartmentNotFoundException(
                        "Department not found with ID: " + dto.getDepartmentId()
                ));
        logger.info("Department found: {}", department.getName());

        Employee employee = new Employee();

        employee.setName(dto.getName());
        employee.setEmail(dto.getEmail());
        employee.setSalary(dto.getSalary());

        // Assign department to employee
        employee.setDepartment(department);
        logger.info("Department assigned to employee: {}",
                employee.getDepartment().getName());

        Employee savedEmployee = employeeRepository.save(employee);

        logger.info("Employee created successfully with ID: {}",
                savedEmployee.getId());

        return convertToDTO(savedEmployee);
    }

    // Get all
    @PreAuthorize("hasAuthority('VIEW_EMPLOYEE')")
    public List<EmployeeResponseDTO> getAllEmployees() {
        return employeeRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Get by ID
    @PreAuthorize("hasAuthority('VIEW_EMPLOYEE')")
    @Cacheable(value = "employees", key = "#id")
    public EmployeeResponseDTO getEmployeeById(Long id) {
    	logger.info("Fetching employee {} from MySQL database", id);
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with ID: " + id
                        )
                );

        return convertToDTO(employee);
    }

    // Full update
   
    @PreAuthorize("hasAuthority('UPDATE_EMPLOYEE')")
    @Transactional
    @CachePut(value="employees", key="#id")
    public EmployeeResponseDTO updateEmployee(Long id, EmployeeRequestDTO dto) {

        logger.info("Employee update started for ID: {}", id);

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Employee not found for update. ID: {}", id);
                    return new EmployeeNotFoundException(
                            "Employee not found with ID: " + id
                    );
                });

        // Update basic employee details
        employee.setName(dto.getName());
        employee.setEmail(dto.getEmail());
        employee.setSalary(dto.getSalary());

        // Fetch the department using departmentId
        Department department = departmentRepository.findById(dto.getDepartmentId())
        		.orElseThrow(() -> new DepartmentNotFoundException(
        		        "Department not found with ID: " + dto.getDepartmentId()
        		));
        logger.info("Department ID received: {}", dto.getDepartmentId());
        logger.info("Department fetched: {}", department.getName());

        // Assign the department to employee
        employee.setDepartment(department);

logger.info("Employee department assigned: {}",
        employee.getDepartment().getName());

        Employee updatedEmployee = employeeRepository.save(employee);

        logger.info("Employee updated successfully with ID: {}",
                updatedEmployee.getId());

        return convertToDTO(updatedEmployee);
    }

    // Delete
    
    @PreAuthorize("hasAuthority('DELETE_EMPLOYEE')")
    @CacheEvict(value ="employees", key="#id")
    public void deleteEmployee(Long id) {

        logger.info("Employee deletion started for ID: {}", id);

        if (!employeeRepository.existsById(id)) {
            logger.warn("Employee not found for deletion. ID: {}", id);

            throw new EmployeeNotFoundException(
                    "Employee not found with ID: " + id
            );
        }

        employeeRepository.deleteById(id);

        logger.info("Employee deleted successfully with ID: {}", id);
    }

    // Pagination and sorting
    public Page<EmployeeResponseDTO> getEmployees(
            int page,
            int size,
            String sortBy,
            String direction) {

        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return employeeRepository.findAll(pageable)
                .map(this::convertToDTO);
    }

    // Search by name
    public List<EmployeeResponseDTO> searchByName(String name) {
        return employeeRepository
                .findByNameContainingIgnoreCase(name)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Filter by salary
    public List<EmployeeResponseDTO> filterBySalary(double salary) {
        return employeeRepository
                .findBySalaryGreaterThan(salary)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }
}
