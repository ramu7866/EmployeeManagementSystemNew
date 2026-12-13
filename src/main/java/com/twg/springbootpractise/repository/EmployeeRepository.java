package com.twg.springbootpractise.repository;

import com.twg.springbootpractise.entity.Employee;

import org.springframework.data.domain.Sort.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.util.Streamable;

import java.util.List;

public interface EmployeeRepository
        extends JpaRepository<Employee, Long> {

	List<Employee> findByNameContainingIgnoreCase(String name);

	List<Employee> findBySalaryGreaterThan(double salary);
	

    
}