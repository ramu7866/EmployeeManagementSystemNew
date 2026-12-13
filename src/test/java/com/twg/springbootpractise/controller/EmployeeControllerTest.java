
package com.twg.springbootpractise.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.twg.springbootpractise.dto.EmployeeRequestDTO;
import com.twg.springbootpractise.dto.EmployeeResponseDTO;
import com.twg.springbootpractise.service.EmployeeService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class EmployeeControllerTest {

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private EmployeeController employeeController;

    @Test
    void testCreateEmployee() {

        // Arrange
        EmployeeRequestDTO dto = new EmployeeRequestDTO();
        dto.setName("Ravi");
        dto.setEmail("ravi@gmail.com");
        dto.setSalary(50000.0);
        dto.setDepartmentId(1L);

        EmployeeResponseDTO response = new EmployeeResponseDTO(
                10L,
                "Ravi",
                "ravi@gmail.com",
                50000.0,
                1L,
                "IT"
        );

        when(employeeService.createEmployee(dto))
                .thenReturn(response);

        // Act
        ResponseEntity<EmployeeResponseDTO> result =
                employeeController.createEmployee(dto);

        // Assert
        assertEquals(HttpStatus.CREATED, result.getStatusCode());

        assertNotNull(result.getBody());

        assertEquals(10L, result.getBody().getId());
        assertEquals("Ravi", result.getBody().getName());
        assertEquals("ravi@gmail.com", result.getBody().getEmail());
        assertEquals(50000.0, result.getBody().getSalary());
        assertEquals(1L, result.getBody().getDepartmentId());
        assertEquals("IT", result.getBody().getDepartmentName());

        verify(employeeService).createEmployee(dto);
        verifyNoMoreInteractions(employeeService);
    }

    @Test
    void testGetAllEmployees() {

        EmployeeResponseDTO employee = new EmployeeResponseDTO(
                10L,
                "Ravi",
                "ravi@gmail.com",
                50000.0,
                1L,
                "IT"
        );

        when(employeeService.getAllEmployees())
                .thenReturn(List.of(employee));

        ResponseEntity<List<EmployeeResponseDTO>> result =
                employeeController.getAllEmployees();

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());

        assertEquals(1, result.getBody().size());

        EmployeeResponseDTO actual = result.getBody().get(0);

        assertEquals(10L, actual.getId());
        assertEquals("Ravi", actual.getName());
        assertEquals("ravi@gmail.com", actual.getEmail());
        assertEquals(50000.0, actual.getSalary());
        assertEquals(1L, actual.getDepartmentId());
        assertEquals("IT", actual.getDepartmentName());

        verify(employeeService).getAllEmployees();
        verifyNoMoreInteractions(employeeService);
    }
    @Test
    void testGetEmployeeById() {

        EmployeeResponseDTO employee = new EmployeeResponseDTO(
                10L,
                "Ravi",
                "ravi@gmail.com",
                50000.0,
                1L,
                "IT"
        );

        when(employeeService.getEmployeeById(10L))
                .thenReturn(employee);

        ResponseEntity<EmployeeResponseDTO> result =
                employeeController.getEmployeeById(10L);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());

        EmployeeResponseDTO actual = result.getBody();

        assertEquals(10L, actual.getId());
        assertEquals("Ravi", actual.getName());
        assertEquals("ravi@gmail.com", actual.getEmail());
        assertEquals(50000.0, actual.getSalary());
        assertEquals(1L, actual.getDepartmentId());
        assertEquals("IT", actual.getDepartmentName());

        verify(employeeService).getEmployeeById(10L);
        verifyNoMoreInteractions(employeeService);
    }
    
    
    @Test
    void testUpdateEmployee() {

        EmployeeRequestDTO dto = new EmployeeRequestDTO();
        dto.setName("Ravi Updated");
        dto.setEmail("raviupdated@gmail.com");
        dto.setSalary(60000.0);
        dto.setDepartmentId(1L);

        EmployeeResponseDTO response = new EmployeeResponseDTO(
                10L,
                "Ravi Updated",
                "raviupdated@gmail.com",
                60000.0,
                1L,
                "IT"
        );

        when(employeeService.updateEmployee(10L, dto))
                .thenReturn(response);

        ResponseEntity<EmployeeResponseDTO> result =
                employeeController.updateEmployee(10L, dto);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());

        EmployeeResponseDTO actual = result.getBody();

        assertEquals(10L, actual.getId());
        assertEquals("Ravi Updated", actual.getName());
        assertEquals("raviupdated@gmail.com", actual.getEmail());
        assertEquals(60000.0, actual.getSalary());
        assertEquals(1L, actual.getDepartmentId());
        assertEquals("IT", actual.getDepartmentName());

        verify(employeeService).updateEmployee(10L, dto);
        verifyNoMoreInteractions(employeeService);
    }
    
    
    @Test
    void testDeleteEmployee() {

        doNothing().when(employeeService).deleteEmployee(10L);

        ResponseEntity<Void> result =
                employeeController.deleteEmployee(10L);

        assertEquals(HttpStatus.NO_CONTENT, result.getStatusCode());
        assertNull(result.getBody());

        verify(employeeService, times(1)).deleteEmployee(10L);
        verifyNoMoreInteractions(employeeService);
    }
    
    @Test
    void testGetEmployees() {

        EmployeeResponseDTO employee = new EmployeeResponseDTO(
                10L, "Ravi", "ravi@gmail.com", 50000.0, 1L, "IT");

        Page<EmployeeResponseDTO> employeePage =
                new PageImpl<>(List.of(employee), PageRequest.of(0, 5), 1);

        when(employeeService.getEmployees(0, 5, "name", "asc"))
                .thenReturn(employeePage);

        ResponseEntity<Page<EmployeeResponseDTO>> result =
                employeeController.getEmployees(0, 5, "name", "asc");

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());

        // Pagination assertions
        assertEquals(1, result.getBody().getTotalElements());
        assertEquals(1, result.getBody().getTotalPages());
        assertEquals(0, result.getBody().getNumber());
        assertEquals(5, result.getBody().getSize());
        assertEquals(1, result.getBody().getNumberOfElements());

        // Employee details
        EmployeeResponseDTO actual = result.getBody().getContent().get(0);

        assertEquals(10L, actual.getId());
        assertEquals("Ravi", actual.getName());
        assertEquals("ravi@gmail.com", actual.getEmail());
        assertEquals(50000.0, actual.getSalary());
        assertEquals(1L, actual.getDepartmentId());
        assertEquals("IT", actual.getDepartmentName());

        verify(employeeService).getEmployees(0, 5, "name", "asc");
        verifyNoMoreInteractions(employeeService);
    }
    
    @Test
    void testSearchByName() {

        EmployeeResponseDTO employee = new EmployeeResponseDTO(
                10L, "Ravi", "ravi@gmail.com", 50000.0, 1L, "IT");

        when(employeeService.searchByName("Ravi"))
                .thenReturn(List.of(employee));

        ResponseEntity<List<EmployeeResponseDTO>> result =
                employeeController.searchByName("Ravi");

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(1, result.getBody().size());

        EmployeeResponseDTO actual = result.getBody().get(0);

        assertEquals(10L, actual.getId());
        assertEquals("Ravi", actual.getName());
        assertEquals("ravi@gmail.com", actual.getEmail());
        assertEquals(50000.0, actual.getSalary());
        assertEquals(1L, actual.getDepartmentId());
        assertEquals("IT", actual.getDepartmentName());

        verify(employeeService).searchByName("Ravi");
        verifyNoMoreInteractions(employeeService);
    }
    
    
    @Test
    void testFilterBySalary() {

        EmployeeResponseDTO employee = new EmployeeResponseDTO(
                10L, "Ravi", "ravi@gmail.com", 50000.0, 1L, "IT");

        when(employeeService.filterBySalary(40000.0))
                .thenReturn(List.of(employee));

        ResponseEntity<List<EmployeeResponseDTO>> result =
                employeeController.filterBySalary(40000.0);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNotNull(result.getBody());
        assertEquals(1, result.getBody().size());

        EmployeeResponseDTO actual = result.getBody().get(0);

        assertEquals(10L, actual.getId());
        assertEquals("Ravi", actual.getName());
        assertEquals("ravi@gmail.com", actual.getEmail());
        assertEquals(50000.0, actual.getSalary());
        assertEquals(1L, actual.getDepartmentId());
        assertEquals("IT", actual.getDepartmentName());

        verify(employeeService).filterBySalary(40000.0);
        verifyNoMoreInteractions(employeeService);
    }
    
}
