
package com.twg.springbootpractise.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import static org.mockito.Mockito.when;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.ArgumentMatchers.anyLong;

import com.twg.springbootpractise.exception.DepartmentHasEmployeesException;
import com.twg.springbootpractise.exception.DepartmentNotFoundException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.twg.springbootpractise.dto.DepartmentResponseDTO;
import com.twg.springbootpractise.entity.Department;
import com.twg.springbootpractise.entity.Employee;
import com.twg.springbootpractise.repository.DepartmentRepository;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;

    @InjectMocks
    private DepartmentService departmentService;

    @Test
    void testGetDepartmentById() {

        Department department = new Department();
        department.setId(1L);
        department.setName("IT");

        when(departmentRepository.findById(1L))
        .thenReturn(Optional.of(department));

        Department result =
                departmentService.getDepartmentById(1L);
        assertEquals(1L, result.getId());
        assertEquals("IT", result.getName());

        verify(departmentRepository).findById(1L);
        verifyNoMoreInteractions(departmentRepository);
    }
    
    
    @Test
    void testGetDepartmentByIdNotFound() {
    	when(departmentRepository.findById(999L))
    	     .thenReturn(Optional.empty());
    	
    	assertThrows(
    			DepartmentNotFoundException.class,
    			()->departmentService.getDepartmentById(999L)
    			);
    	verify(departmentRepository).findById(999L);
    	verifyNoMoreInteractions(departmentRepository);
    }
    
    @Test
    void testCreateDepartment() {

        Department department = new Department();
        department.setName("HR");

        when(departmentRepository.save(department))
                .thenReturn(department);

        Department result =
                departmentService.createDepartment(department);

        assertEquals("HR", result.getName());

        verify(departmentRepository).save(
                org.mockito.ArgumentMatchers.argThat(d ->
                        d.getName().equals("HR")
                )
        );
        verifyNoMoreInteractions(departmentRepository);
    }
    
    @Test
    void testGetAllDepartments() {

        Department d1 = new Department();
        d1.setId(1L);
        d1.setName("IT");

        Department d2 = new Department();
        d2.setId(2L);
        d2.setName("HR");

        when(departmentRepository.findAll())
                .thenReturn(List.of(d1, d2));

        List<Department> result =
                departmentService.getAllDepartments();

        assertEquals(2, result.size());
        assertEquals("IT", result.get(0).getName());
        assertEquals("HR", result.get(1).getName());
        assertEquals(1L, result.get(0).getId());
        assertEquals(2L, result.get(1).getId());

        verify(departmentRepository).findAll();
        verifyNoMoreInteractions(departmentRepository);
    }
    
    @Test
    void testGetDepartmentWithEmployees() {
        Department department = new Department();
        department.setId(1L);
        department.setName("IT");

        Employee employee = new Employee();
        employee.setId(10L);
        employee.setName("Ravi");

        department.setEmployees(new ArrayList<>(List.of(employee)));

        when(departmentRepository.findById(1L))
                .thenReturn(Optional.of(department));

        DepartmentResponseDTO result =
                departmentService.getDepartmentWithEmployees(1L);

        assertEquals(1L, result.getId());
        assertEquals("IT", result.getName());
        assertEquals(1, result.getEmployees().size());

        assertEquals(10L, result.getEmployees().get(0).getId());
        assertEquals("Ravi", result.getEmployees().get(0).getName());

        verify(departmentRepository).findById(1L);
        verifyNoMoreInteractions(departmentRepository);
    }
    
    @Test
    void testGetDepartmentWithEmployeesNotFound() {

        when(departmentRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                DepartmentNotFoundException.class,
                () -> departmentService.getDepartmentWithEmployees(999L)
        );

        verify(departmentRepository).findById(999L);
        verifyNoMoreInteractions(departmentRepository);
    }
    
    @Test
    void testDeleteDepartmentWithEmployees() {

        Department department = new Department();
        department.setId(1L);
        department.setName("IT");

        department.setEmployees(new ArrayList<>());
        department.getEmployees().add(new Employee());

        when(departmentRepository.findById(1L))
                .thenReturn(Optional.of(department));

        assertThrows(
                DepartmentHasEmployeesException.class,
                () -> departmentService.deleteDepartment(1L)
        );

        
        verify(departmentRepository).findById(1L);
        verify(departmentRepository, org.mockito.Mockito.never())
                .delete(org.mockito.ArgumentMatchers.any(Department.class));
        verifyNoMoreInteractions(departmentRepository);
    }
    
  
    @Test
    void testDeleteDepartmentSuccessfully() {
        Department department = new Department();
        department.setId(1L);
        department.setName("IT");
        department.setEmployees(new ArrayList<>());

        when(departmentRepository.findById(1L))
                .thenReturn(Optional.of(department));

        departmentService.deleteDepartment(1L);

        verify(departmentRepository).findById(1L);
        verify(departmentRepository).delete(department);
        verifyNoMoreInteractions(departmentRepository);
    }
    
    @Test
    void testDeleteDepartmentNotFound() {
        when(departmentRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(DepartmentNotFoundException.class,
                () -> departmentService.deleteDepartment(999L));

        verify(departmentRepository).findById(999L);

        verify(departmentRepository, org.mockito.Mockito.never())
                .delete(org.mockito.ArgumentMatchers.any(Department.class));

        verifyNoMoreInteractions(departmentRepository);
    }
    
    
    
    
    
    
    
    
}
