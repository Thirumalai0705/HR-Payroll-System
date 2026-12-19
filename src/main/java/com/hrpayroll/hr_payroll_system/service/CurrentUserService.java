package com.hrpayroll.hr_payroll_system.service;

import com.hrpayroll.hr_payroll_system.entity.User;
import com.hrpayroll.hr_payroll_system.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getCurrentUser() {
        String username = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public Long getCurrentEmployeeId() {
        User user = getCurrentUser();

        if (user.getEmployeeId() == null) {
            throw new RuntimeException("Employee account is not linked");
        }

        return user.getEmployeeId();
    }
}
