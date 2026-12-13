
package com.twg.springbootpractise.service;
import com.twg.springbootpractise.exception.DepartmentNotFoundException;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.twg.springbootpractise.dto.DepartmentResponseDTO;
import com.twg.springbootpractise.entity.Department;
import com.twg.springbootpractise.repository.DepartmentRepository;

@SpringBootTest
@Transactional
class DepartmentIntegrationTest {

    @Autowired
    private DepartmentService departmentService;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Test
    void testGetDepartmentWithEmployees() {

        // Arrange: Create a department
        Department department = new Department();
        department.setName("Integration Testing");

        Department savedDepartment = departmentRepository.save(department);

        // Act: Retrieve department through service
        DepartmentResponseDTO result =
                departmentService.getDepartmentWithEmployees(savedDepartment.getId());

        // Assert: Verify response
        assertNotNull(result);
        assertEquals(savedDepartment.getId(), result.getId());
        assertEquals("Integration Testing", result.getName());
        assertNotNull(result.getEmployees());
        assertTrue(result.getEmployees().isEmpty());
    }
    
    

@Test
void testCreateAndGetDepartment() {

    // Arrange
    Department department = new Department();
    department.setName("Java Development");

    // Act: Create department
    Department created =
            departmentService.createDepartment(department);

    // Act: Retrieve department
    Department retrieved =
            departmentService.getDepartmentById(created.getId());

    // Assert
    assertNotNull(created.getId());
    assertEquals("Java Development", retrieved.getName());
    assertEquals(created.getId(), retrieved.getId());
}

@Test
void testDeleteDepartment() {

    // Arrange
    Department department = new Department();
    department.setName("Temporary Department");

    Department saved =
            departmentService.createDepartment(department);

    // Act
    departmentService.deleteDepartment(saved.getId());

    // Assert
    assertThrows(
            DepartmentNotFoundException.class,
            () -> departmentService.getDepartmentById(saved.getId())
    );
}

}
