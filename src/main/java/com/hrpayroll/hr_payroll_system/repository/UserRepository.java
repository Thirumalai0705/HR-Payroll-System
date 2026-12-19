package com.hrpayroll.hr_payroll_system.repository;

import com.hrpayroll.hr_payroll_system.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmployeeId(Long employeeId);
}