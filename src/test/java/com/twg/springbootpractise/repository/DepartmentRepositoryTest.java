
package com.twg.springbootpractise.repository;

import static org.junit.jupiter.api.Assertions.*;

import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.cache.CacheManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;

import com.twg.springbootpractise.entity.Department;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
class DepartmentRepositoryTest {

    @Autowired
    private DepartmentRepository departmentRepository;

    @MockitoBean
    private CacheManager cacheManager;
    
    // Test 1: Save department
    @Test
    void testSaveDepartment() {

        Department department = new Department();
        department.setName("Testing");

        Department saved = departmentRepository.save(department);

        assertNotNull(saved.getId());
        assertEquals("Testing", saved.getName());

        assertTrue(departmentRepository.existsById(saved.getId()));
    }

    // Test 2: Find department by ID
    @Test
    void testFindDepartmentById() {

        Department department = new Department();
        department.setName("Finance");

        Department saved = departmentRepository.save(department);

        Department result = departmentRepository.findById(saved.getId())
                .orElseThrow();

        assertEquals(saved.getId(), result.getId());
        assertEquals("Finance", result.getName());
    }

    // Test 3: Find department by nonexistent ID
    @Test
    void testFindDepartmentByIdNotFound() {

        assertTrue(departmentRepository.findById(-1L).isEmpty());
    }

    // Test 4: Save departments with different names
    @ParameterizedTest
    @ValueSource(strings = {"IT", "HR", "Finance"})
    void testDepartmentName(String name) {

        Department department = new Department();
        department.setName(name);

        Department saved = departmentRepository.save(department);

        assertNotNull(saved.getId());
        assertEquals(name, saved.getName());
    }
}
