package com.twg.springbootpractise.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class EmployeeSummaryDTOTest {

    @Test
    void testEmployeeSummaryDTO() {

        EmployeeSummaryDTO dto =
                new EmployeeSummaryDTO(10L, "Ravi");

        assertEquals(10L, dto.getId());
        assertEquals("Ravi", dto.getName());
    }
}