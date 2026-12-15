package com.hrpayroll.hrpayrollsystem.repository;

import com.hrpayroll.hrpayrollsystem.entity.Payroll;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PayrollRepository extends JpaRepository<Payroll, Integer> {

}