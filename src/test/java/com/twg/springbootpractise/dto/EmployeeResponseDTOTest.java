package com.twg.springbootpractise.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class EmployeeResponseDTOTest {

    @Test
    void testEmployeeResponseDTO() {

        EmployeeResponseDTO dto = new EmployeeResponseDTO(
                10L,
                "Ravi",
                "ravi@gmail.com",
                50000.0,
                1L,
                "IT"
        );

        // Test getters
        assertEquals(10L, dto.getId());
        assertEquals("Ravi", dto.getName());
        assertEquals("ravi@gmail.com", dto.getEmail());
        assertEquals(50000.0, dto.getSalary());
        assertEquals(1L, dto.getDepartmentId());
        assertEquals("IT", dto.getDepartmentName());

        // Test setters
        dto.setDepartmentId(2L);
        dto.setDepartmentName("HR");

        assertEquals(2L, dto.getDepartmentId());
        assertEquals("HR", dto.getDepartmentName());
    }
}