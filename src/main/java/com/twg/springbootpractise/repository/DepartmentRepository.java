package com.twg.springbootpractise.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.twg.springbootpractise.entity.Department;

public interface DepartmentRepository
        extends JpaRepository<Department, Long> {

}