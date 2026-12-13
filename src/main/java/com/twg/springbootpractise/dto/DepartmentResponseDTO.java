package com.twg.springbootpractise.dto;
import java.util.List;

public class DepartmentResponseDTO {
   
     private Long id;
     private String name;
     private List<EmployeeSummaryDTO> employees;

     
     public DepartmentResponseDTO(
    		 Long id, String name, List<EmployeeSummaryDTO>employees
    		 ) {
    	 
    	 this.id=id;
    	 this.name=name;
    	 this.employees=employees;
     }
     
     public Long getId() {
    	 return id;
     }
     
     public String getName() {
    	 return name;
     }
     
     public List<EmployeeSummaryDTO>getEmployees() {
         return employees;
     }
     
     
     
	
}

