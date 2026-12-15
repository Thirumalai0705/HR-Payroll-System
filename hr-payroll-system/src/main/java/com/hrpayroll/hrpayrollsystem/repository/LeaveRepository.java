package com.hrpayroll.hrpayrollsystem.repository;

import com.hrpayroll.hrpayrollsystem.entity.Leave;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LeaveRepository extends JpaRepository<Leave, Integer> {

    List<Leave> findByEmployeeId(Integer employeeId);

    List<Leave> findByStatus(String status);
}