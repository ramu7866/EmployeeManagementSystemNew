
package com.twg.springbootpractise.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.twg.springbootpractise.entity.Employee;
import com.twg.springbootpractise.exception.DepartmentNotFoundException;
import com.twg.springbootpractise.exception.EmployeeNotFoundException;
import com.twg.springbootpractise.entity.Department;
import com.twg.springbootpractise.repository.EmployeeRepository;
import com.twg.springbootpractise.repository.DepartmentRepository;
import static org.mockito.ArgumentMatchers.any;
import com.twg.springbootpractise.dto.EmployeeRequestDTO;
import com.twg.springbootpractise.dto.EmployeeResponseDTO;
import java.util.Optional;
import org.mockito.ArgumentMatchers;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;


@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @InjectMocks
    private EmployeeService employeeService;

    @Test
    void testGetAllEmployees() {

        // Create department
        Department department = new Department();
        department.setId(1L);
        department.setName("IT");

        // Create employee
        Employee employee = new Employee();
        employee.setId(10L);
        employee.setName("Ravi");
        employee.setEmail("ravi@gmail.com");
        employee.setSalary(50000.0);
        employee.setDepartment(department);

        // Mock repository response
        when(employeeRepository.findAll())
                .thenReturn(List.of(employee));

        // Call actual service method
        var result = employeeService.getAllEmployees();

        // Verify
        assertEquals(1, result.size());
        assertEquals(10L, result.get(0).getId());
        assertEquals("Ravi", result.get(0).getName());
        assertEquals("IT", result.get(0).getDepartmentName());
        assertEquals("ravi@gmail.com", result.get(0).getEmail());
        assertEquals(50000.0, result.get(0).getSalary());
        assertEquals(1L, result.get(0).getDepartmentId());
        assertEquals("IT", result.get(0).getDepartmentName());

        verify(employeeRepository).findAll();
    }
    
    @Test
    void testGetEmployeeById() {

        Department department = new Department();
        department.setId(1L);
        department.setName("IT");

        Employee employee = new Employee();
        employee.setId(10L);
        employee.setName("Ravi");
        employee.setEmail("ravi@gmail.com");
        employee.setSalary(50000.0);
        employee.setDepartment(department);

        when(employeeRepository.findById(10L))
                .thenReturn(java.util.Optional.of(employee));

        var result = employeeService.getEmployeeById(10L);

        assertEquals(10L, result.getId());
        assertEquals("Ravi", result.getName());
        assertEquals("IT", result.getDepartmentName());
        assertEquals("ravi@gmail.com", result.getEmail());
        assertEquals(50000.0, result.getSalary());
        assertEquals(1L, result.getDepartmentId());
        assertEquals("IT", result.getDepartmentName());

        verify(employeeRepository).findById(10L);
    }
    @Test
    void testGetEmployeeByIdNotFound() {

        when(employeeRepository.findById(999L))
                .thenReturn(java.util.Optional.empty());

        assertThrows(
            EmployeeNotFoundException.class,
            () -> employeeService.getEmployeeById(999L)
        );

        verify(employeeRepository).findById(999L);
        verifyNoMoreInteractions(employeeRepository);
    }
   
    @Test
    void testCreateEmployee() {

        EmployeeRequestDTO dto = new EmployeeRequestDTO();
        dto.setName("Ravi");
        dto.setEmail("ravi@gmail.com");
        dto.setSalary(50000.0);
        dto.setDepartmentId(1L);

        Department department = new Department();
        department.setId(1L);
        department.setName("IT");

        when(departmentRepository.findById(1L))
                .thenReturn(Optional.of(department));

        when(employeeRepository.save(any(Employee.class)))
                .thenAnswer(invocation -> {
                    Employee employee = invocation.getArgument(0);
                    employee.setId(10L);
                    return employee;
                });

        EmployeeResponseDTO result = employeeService.createEmployee(dto);

        assertEquals(10L, result.getId());
        assertEquals("Ravi", result.getName());
        assertEquals("ravi@gmail.com", result.getEmail());
        assertEquals(50000.0, result.getSalary());
        assertEquals(1L, result.getDepartmentId());
        assertEquals("IT", result.getDepartmentName());

        verify(departmentRepository).findById(1L);

        verify(employeeRepository).save(argThat(employee ->
                employee.getName().equals("Ravi")
                && employee.getEmail().equals("ravi@gmail.com")
                && employee.getSalary() == 50000.0
                && employee.getDepartment().getId().equals(1L)
        ));
    }
    @Test
    void testUpdateEmployee() {

        Department department = new Department();
        department.setId(1L);
        department.setName("IT");

        Employee employee = new Employee();
        employee.setId(10L);
        employee.setName("Old Name");
        employee.setEmail("old@gmail.com");
        employee.setSalary(30000.0);
        employee.setDepartment(department);

        EmployeeRequestDTO dto = new EmployeeRequestDTO();
        dto.setName("New Name");
        dto.setEmail("new@gmail.com");
        dto.setSalary(60000.0);
        dto.setDepartmentId(1L);

        when(employeeRepository.findById(10L))
                .thenReturn(Optional.of(employee));

        when(departmentRepository.findById(1L))
                .thenReturn(Optional.of(department));

        when(employeeRepository.save(any(Employee.class)))
        .thenAnswer(invocation -> invocation.getArgument(0));

        EmployeeResponseDTO result =
                employeeService.updateEmployee(10L, dto);

        assertEquals("New Name", result.getName());
        assertEquals("new@gmail.com", result.getEmail());
        assertEquals(60000.0, result.getSalary());
        assertEquals("IT", result.getDepartmentName());
        assertEquals(10L, result.getId());

        verify(employeeRepository).findById(10L);
        verify(departmentRepository).findById(1L);
        verify(employeeRepository).save(any(Employee.class));
    }
    
    
    @Test
    void testUpdateEmployeeNotFound() {

        EmployeeRequestDTO dto = new EmployeeRequestDTO();
        dto.setName("New Name");
        dto.setEmail("new@gmail.com");
        dto.setSalary(60000.0);
        dto.setDepartmentId(1L);

        when(employeeRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
            EmployeeNotFoundException.class,
            () -> employeeService.updateEmployee(999L, dto)
        );

        verify(employeeRepository).findById(999L);

        verify(departmentRepository, never()).findById(anyLong());
        verify(employeeRepository, never()).save(any(Employee.class));
    }
    
    
    @Test
    void testDeleteEmployee() {

        when(employeeRepository.existsById(10L))
                .thenReturn(true);

        employeeService.deleteEmployee(10L);

        verify(employeeRepository, times(1)).existsById(10L);
        verify(employeeRepository, times(1)).deleteById(10L);
        verifyNoMoreInteractions(employeeRepository);
    }
    
    @Test
    void testDeleteEmployeeNotFound() {

        when(employeeRepository.existsById(999L))
                .thenReturn(false);

        assertThrows(
            EmployeeNotFoundException.class,
            () -> employeeService.deleteEmployee(999L)
        );

        verify(employeeRepository).existsById(999L);
        verify(employeeRepository, never()).deleteById(anyLong());
        verifyNoMoreInteractions(employeeRepository);
    }
    
    
    @Test
    void testGetEmployees() {

        Department department = new Department();
        department.setId(1L);
        department.setName("IT");

        Employee employee = new Employee();
        employee.setId(10L);
        employee.setName("Ravi");
        employee.setEmail("ravi@gmail.com");
        employee.setSalary(50000.0);
        employee.setDepartment(department);

        Pageable pageable = PageRequest.of(
                0, 5, Sort.by("name").ascending()
        );

        Page<Employee> employeePage =
                new PageImpl<>(List.of(employee), pageable, 1);

        when(employeeRepository.findAll(any(Pageable.class)))
                .thenReturn(employeePage);

        Page<EmployeeResponseDTO> result =
                employeeService.getEmployees(0, 5, "name", "asc");

        assertEquals(1, result.getTotalElements());
        assertEquals("Ravi", result.getContent().get(0).getName());
        assertEquals(0, result.getNumber());
        assertEquals(5, result.getSize());

        verify(employeeRepository).findAll(
                ArgumentMatchers.<Pageable>argThat(p ->
                        p.getPageNumber() == 0
                        && p.getPageSize() == 5
                        && p.getSort().getOrderFor("name") != null
                        && p.getSort().getOrderFor("name").isAscending()
                )
                );
        

    }
    
    
    @Test
    void testSearchByName() {

        Department department = new Department();
        department.setId(1L);
        department.setName("IT");

        Employee employee = new Employee();
        employee.setId(10L);
        employee.setName("Ravi");
        employee.setEmail("ravi@gmail.com");
        employee.setSalary(50000.0);
        employee.setDepartment(department);

        when(employeeRepository.findByNameContainingIgnoreCase("rav"))
                .thenReturn(List.of(employee));

        List<EmployeeResponseDTO> result =
                employeeService.searchByName("rav");

        assertEquals(1, result.size());
        assertEquals("Ravi", result.get(0).getName());
        assertEquals(10L, result.get(0).getId());
        assertEquals("ravi@gmail.com", result.get(0).getEmail());
        assertEquals(50000.0, result.get(0).getSalary());
        assertEquals(1L, result.get(0).getDepartmentId());
        assertEquals("IT", result.get(0).getDepartmentName());

        verify(employeeRepository)
                .findByNameContainingIgnoreCase("rav");
    }
    
    
    @Test
    void testFilterBySalary() {

        Department department = new Department();
        department.setId(1L);
        department.setName("IT");

        Employee employee = new Employee();
        employee.setId(10L);
        employee.setName("Ravi");
        employee.setEmail("ravi@gmail.com");
        employee.setSalary(50000.0);
        employee.setDepartment(department);

        when(employeeRepository.findBySalaryGreaterThan(40000.0))
                .thenReturn(List.of(employee));

        List<EmployeeResponseDTO> result =
                employeeService.filterBySalary(40000.0);

        assertEquals(1, result.size());
        assertEquals(50000.0, result.get(0).getSalary());
        assertEquals("Ravi", result.get(0).getName());
        assertEquals(10L, result.get(0).getId());
        assertEquals("ravi@gmail.com", result.get(0).getEmail());
        assertEquals(1L, result.get(0).getDepartmentId());
        assertEquals("IT", result.get(0).getDepartmentName());

        verify(employeeRepository)
                .findBySalaryGreaterThan(40000.0);
    }
    
    @Test
    void testCreateEmployeeDepartmentNotFound() {

        EmployeeRequestDTO dto = new EmployeeRequestDTO();
        dto.setName("Ravi");
        dto.setEmail("ravi@gmail.com");
        dto.setSalary(50000.0);
        dto.setDepartmentId(999L);

        when(departmentRepository.findById(999L))
                .thenReturn(Optional.empty());

        DepartmentNotFoundException exception = assertThrows(
        	    DepartmentNotFoundException.class,
        	    () -> employeeService.createEmployee(dto)
        	);

        assertEquals(
                "Department not found with ID: 999",
                exception.getMessage()
        );

        verify(departmentRepository).findById(999L);
        verify(employeeRepository, never()).save(any(Employee.class));

        verifyNoMoreInteractions(departmentRepository, employeeRepository);
    }
    
    @Test
    void testUpdateEmployeeDepartmentNotFound() {

        Employee employee = new Employee();
        employee.setId(10L);
        employee.setName("Old Name");

        EmployeeRequestDTO dto = new EmployeeRequestDTO();
        dto.setName("New Name");
        dto.setEmail("new@gmail.com");
        dto.setSalary(60000.0);
        dto.setDepartmentId(999L);

        when(employeeRepository.findById(10L))
                .thenReturn(Optional.of(employee));

        when(departmentRepository.findById(999L))
                .thenReturn(Optional.empty());

        DepartmentNotFoundException exception = assertThrows(
                DepartmentNotFoundException.class,
                () -> employeeService.updateEmployee(10L, dto)
        );

        assertEquals(
                "Department not found with ID: 999",
                exception.getMessage()
        );

        verify(employeeRepository).findById(10L);
        verify(departmentRepository).findById(999L);
        verify(employeeRepository, never()).save(any(Employee.class));

        verifyNoMoreInteractions(employeeRepository, departmentRepository);
    }
    
    @Test
    void testGetEmployeesDescending() {

        Department department = new Department();
        department.setId(1L);
        department.setName("IT");

        Employee employee = new Employee();
        employee.setId(10L);
        employee.setName("Ravi");
        employee.setEmail("ravi@gmail.com");
        employee.setSalary(50000.0);
        employee.setDepartment(department);

        Pageable pageable = PageRequest.of(
                0, 5, Sort.by("name").descending()
        );

        Page<Employee> employeePage =
                new PageImpl<>(List.of(employee), pageable, 1);

        when(employeeRepository.findAll(any(Pageable.class)))
                .thenReturn(employeePage);

        Page<EmployeeResponseDTO> result =
                employeeService.getEmployees(0, 5, "name", "desc");

        assertEquals(1, result.getTotalElements());
        assertEquals("Ravi", result.getContent().get(0).getName());

        verify(employeeRepository).findAll(
                ArgumentMatchers.<Pageable>argThat(p ->
                        p.getPageNumber() == 0
                        && p.getPageSize() == 5
                        && p.getSort().getOrderFor("name") != null
                        && p.getSort().getOrderFor("name").isDescending()
                )
        );
    }
    @Test
    void testGetAllEmployeesEmpty() {

        when(employeeRepository.findAll())
                .thenReturn(List.of());

        var result = employeeService.getAllEmployees();

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(employeeRepository).findAll();
    }
    
    @Test
    void testGetAllEmployeesWithNullDepartment() {

        Employee employee = new Employee();
        employee.setId(20L);
        employee.setName("Suresh");
        employee.setEmail("suresh@gmail.com");
        employee.setSalary(40000.0);
        employee.setDepartment(null);

        when(employeeRepository.findAll())
                .thenReturn(List.of(employee));

        List<EmployeeResponseDTO> result =
                employeeService.getAllEmployees();

        assertEquals(1, result.size());

        EmployeeResponseDTO dto = result.get(0);

        assertEquals(20L, dto.getId());
        assertEquals("Suresh", dto.getName());
        assertNull(dto.getDepartmentId());
        assertNull(dto.getDepartmentName());

        verify(employeeRepository).findAll();
    }
    
    
    
}
