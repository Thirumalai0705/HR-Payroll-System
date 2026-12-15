package com.hrpayroll.hrpayrollsystem.repository;

import com.hrpayroll.hrpayrollsystem.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Integer> {

}