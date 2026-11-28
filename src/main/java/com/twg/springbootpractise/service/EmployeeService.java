package com.twg.springbootpractise.service;

import com.twg.springbootpractise.dto.EmployeeRequestDTO;
import com.twg.springbootpractise.dto.EmployeeResponseDTO;
import com.twg.springbootpractise.entity.Employee;
import com.twg.springbootpractise.exception.EmployeeNotFoundException;
import com.twg.springbootpractise.repository.EmployeeRepository;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    // Entity ni Response DTO ga convert cheyadam
    private EmployeeResponseDTO convertToDTO(Employee employee) {
        return new EmployeeResponseDTO(
        		 employee.getId(),
                 employee.getName(),
                 employee.getEmail(),
                 employee.getSalary()
        );
    }

    // Create
    public EmployeeResponseDTO createEmployee(EmployeeRequestDTO dto) {
    	

        System.out.println("DTO Name: " + dto.getName());
        System.out.println("DTO Email: " + dto.getEmail());
        System.out.println("DTO Salary: " + dto.getSalary());

        Employee employee = new Employee();
        employee.setName(dto.getName());
        employee.setEmail(dto.getEmail());
        employee.setSalary(dto.getSalary());

        Employee savedEmployee = employeeRepository.save(employee);

        return convertToDTO(savedEmployee);
    }

    // Get all
    public List<EmployeeResponseDTO> getAllEmployees() {
        return employeeRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Get by ID
    public EmployeeResponseDTO getEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with ID: " + id
                        )
                );

        return convertToDTO(employee);
    }

    // Full update
    @Transactional
    public EmployeeResponseDTO updateEmployee(
            Long id,
            EmployeeRequestDTO dto) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() ->
                        new EmployeeNotFoundException(
                                "Employee not found with ID: " + id
                        )
                );

        employee.setName(dto.getName());
        employee.setEmail(dto.getEmail());
        employee.setSalary(dto.getSalary());

        return convertToDTO(employeeRepository.save(employee));
    }

    // Delete
    public void deleteEmployee(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new EmployeeNotFoundException(
                    "Employee not found with ID: " + id
            );
        }

        employeeRepository.deleteById(id);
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