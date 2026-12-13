
package com.twg.springbootpractise.dto;

public class EmployeeSummaryDTO {

    private Long id;
    private String name;

    // Constructor
    public EmployeeSummaryDTO(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
