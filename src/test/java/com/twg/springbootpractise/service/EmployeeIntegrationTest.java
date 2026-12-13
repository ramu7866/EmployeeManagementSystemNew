
package com.twg.springbootpractise.service;

import static org.junit.jupiter.api.Assertions.*;
import com.twg.springbootpractise.exception.EmployeeNotFoundException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.test.context.support.WithMockUser;


import com.twg.springbootpractise.dto.EmployeeRequestDTO;
import com.twg.springbootpractise.dto.EmployeeResponseDTO;
import com.twg.springbootpractise.entity.Department;
import com.twg.springbootpractise.repository.DepartmentRepository;

@SpringBootTest
@Transactional
class EmployeeIntegrationTest {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Test
    @WithMockUser(authorities = {"CREATE_EMPLOYEE", "VIEW_EMPLOYEE"})
    void testCreateAndGetEmployee() {

        // Arrange: Create department
        Department department = new Department();
        department.setName("Integration Testing");

        Department savedDepartment = departmentRepository.save(department);

        // Prepare employee request
        EmployeeRequestDTO dto = new EmployeeRequestDTO();
        dto.setName("Ramu");
        dto.setEmail("ramu@test.com");
        dto.setSalary(30000);
        dto.setDepartmentId(savedDepartment.getId());

        // Act: Create employee
        EmployeeResponseDTO created =
                employeeService.createEmployee(dto);

        // Assert: Verify created employee
        assertNotNull(created);
        assertNotNull(created.getId());
        assertEquals("Ramu", created.getName());
        assertEquals("ramu@test.com", created.getEmail());
        assertEquals(30000, created.getSalary());
        assertEquals(savedDepartment.getId(), created.getDepartmentId());

        // Act: Retrieve employee
        EmployeeResponseDTO retrieved =
                employeeService.getEmployeeById(created.getId());

        // Assert: Verify retrieved employee
        assertNotNull(retrieved);
        assertEquals(created.getId(), retrieved.getId());
        assertEquals("Ramu", retrieved.getName());
        assertEquals("Integration Testing", retrieved.getDepartmentName());
    }
    

@Test
@WithMockUser(authorities = {
        "CREATE_EMPLOYEE",
        "VIEW_EMPLOYEE",
        "UPDATE_EMPLOYEE",
        "DELETE_EMPLOYEE"
})
void testUpdateAndDeleteEmployee() {

    // Arrange: Create department
    Department department = new Department();
    department.setName("Testing Department");

    Department savedDepartment = departmentRepository.save(department);

    // Create employee
    EmployeeRequestDTO dto = new EmployeeRequestDTO();
    dto.setName("Ramu");
    dto.setEmail("ramu@test.com");
    dto.setSalary(30000);
    dto.setDepartmentId(savedDepartment.getId());

    EmployeeResponseDTO created =
            employeeService.createEmployee(dto);

    // Act: Update employee
    EmployeeRequestDTO updateDto = new EmployeeRequestDTO();
    updateDto.setName("Ramu Updated");
    updateDto.setEmail("ramu.updated@test.com");
    updateDto.setSalary(45000);
    updateDto.setDepartmentId(savedDepartment.getId());

    EmployeeResponseDTO updated =
            employeeService.updateEmployee(created.getId(), updateDto);

    // Assert: Verify updated details
    assertEquals(created.getId(), updated.getId());
    assertEquals("Ramu Updated", updated.getName());
    assertEquals("ramu.updated@test.com", updated.getEmail());
    assertEquals(45000, updated.getSalary());

    // Act: Delete employee
    employeeService.deleteEmployee(created.getId());

    // Assert: Verify employee no longer exists
    

    assertThrows(
            EmployeeNotFoundException.class,
            () -> employeeService.getEmployeeById(created.getId())
    );
}

}
