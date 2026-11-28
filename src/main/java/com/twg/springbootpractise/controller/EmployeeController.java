package com.twg.springbootpractise.controller;


import com.twg.springbootpractise.dto.EmployeeRequestDTO;
import com.twg.springbootpractise.dto.EmployeeResponseDTO;
import com.twg.springbootpractise.service.EmployeeService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // Create employee
    
    
    @PostMapping
    public ResponseEntity<EmployeeResponseDTO> createEmployee(
            @Valid @RequestBody EmployeeRequestDTO dto) {

        EmployeeResponseDTO response =
                employeeService.createEmployee(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all employees
    @GetMapping
    public ResponseEntity<List<EmployeeResponseDTO>> getAllEmployees() {
        return ResponseEntity.ok(employeeService.getAllEmployees());
    }

    // Get employee by ID
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponseDTO> getEmployeeById(
            @PathVariable Long id) {

        return ResponseEntity.ok(employeeService.getEmployeeById(id));
    }

    // Full update
    @PutMapping("/{id}")
    public ResponseEntity<EmployeeResponseDTO> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequestDTO dto) {

        return ResponseEntity.ok(
                employeeService.updateEmployee(id, dto)
        );
    }

    // Delete employee
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(
            @PathVariable Long id) {

        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }

    // Pagination and sorting
    @GetMapping("/page")
    public ResponseEntity<Page<EmployeeResponseDTO>> getEmployees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {

        return ResponseEntity.ok(
                employeeService.getEmployees(page, size, sortBy, direction)
        );
    }

    // Search by name
    @GetMapping("/search")
    public ResponseEntity<List<EmployeeResponseDTO>> searchByName(
            @RequestParam String name) {

        return ResponseEntity.ok(employeeService.searchByName(name));
    }

    // Filter by salary
    @GetMapping("/filter")
    public ResponseEntity<List<EmployeeResponseDTO>> filterBySalary(
            @RequestParam double salary) {

        return ResponseEntity.ok(employeeService.filterBySalary(salary));
    }
}
