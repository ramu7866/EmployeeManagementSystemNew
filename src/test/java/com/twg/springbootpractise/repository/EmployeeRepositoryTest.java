
package com.twg.springbootpractise.repository;

import static org.junit.jupiter.api.Assertions.*;


import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.cache.CacheManager;

import com.twg.springbootpractise.entity.Department;
import com.twg.springbootpractise.entity.Employee;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;
    
    @MockitoBean
    private CacheManager cacheManager;

    @Autowired
    private DepartmentRepository departmentRepository;

    // Helper method
    private Employee createEmployee(String name, double salary) {

        String uniqueEmail = UUID.randomUUID() + "@test.com";

        Department department = new Department();
        department.setName("Testing Department");

        Department savedDepartment = departmentRepository.save(department);

        Employee employee = new Employee();
        employee.setName(name);
        employee.setEmail(uniqueEmail);
        employee.setSalary(salary);
        employee.setDepartment(savedDepartment);

        return employeeRepository.save(employee);
    }

    // Test 1: Save employee
    @Test
    void testSaveEmployee() {

        Employee saved = createEmployee("Ravi", 50000);

        assertNotNull(saved.getId());
        assertEquals("Ravi", saved.getName());
        assertEquals(50000.0, saved.getSalary());
        assertTrue(employeeRepository.existsById(saved.getId()));
    }

    // Test 2: Find employee by ID
    @Test
    void testFindEmployeeById() {

        Employee saved = createEmployee("Ravi", 50000);

        Employee result = employeeRepository.findById(saved.getId())
                .orElseThrow();

        assertEquals(saved.getId(), result.getId());
        assertEquals("Ravi", result.getName());
    }

    // Test 3: Find employee by nonexistent ID
    @Test
    void testFindEmployeeByIdNotFound() {

        assertTrue(employeeRepository.findById(-1L).isEmpty());
    }

    // Test 4: Find employees by name ignoring case
    @Test
    void testFindByNameContainingIgnoreCase() {

        String uniqueName = "RepoSearch" + UUID.randomUUID();

        Employee saved = createEmployee(uniqueName, 50000);

        List<Employee> result =
                employeeRepository.findByNameContainingIgnoreCase(
                        uniqueName.toLowerCase());

        assertTrue(result.stream()
                .anyMatch(employee -> employee.getId().equals(saved.getId())));

        assertTrue(result.stream()
                .allMatch(employee -> employee.getName()
                        .toLowerCase().contains(uniqueName.toLowerCase())));
    }

    // Test 5: Find employees by salary greater than
    @Test
    void testFindBySalaryGreaterThan() {

        double salary = 987654321.0;

        Employee saved = createEmployee("HighSalaryEmployee", salary);

        List<Employee> result =
                employeeRepository.findBySalaryGreaterThan(salary - 1);

        assertTrue(result.stream()
                .anyMatch(employee -> employee.getId().equals(saved.getId())));

        assertTrue(result.stream()
                .allMatch(employee -> employee.getSalary() > salary - 1));
    }

    // Test 6: Find all employees
    @Test
    void testFindAllEmployees() {

        Employee employee1 = createEmployee("EmployeeOne", 50000);
        Employee employee2 = createEmployee("EmployeeTwo", 60000);

        List<Employee> result = employeeRepository.findAll();

        assertTrue(result.stream()
                .anyMatch(employee -> employee.getId().equals(employee1.getId())));

        assertTrue(result.stream()
                .anyMatch(employee -> employee.getId().equals(employee2.getId())));
    }

    // Test 7: Delete employee
    @Test
    void testDeleteEmployee() {

        Employee saved = createEmployee("DeleteEmployee", 50000);

        employeeRepository.deleteById(saved.getId());

        assertTrue(employeeRepository.findById(saved.getId()).isEmpty());
    }
}
