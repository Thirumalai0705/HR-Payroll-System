package com.hrpayroll.hrpayrollsystem.repository;

import com.hrpayroll.hrpayrollsystem.entity.User;
import com.hrpayroll.hrpayrollsystem.entity.UserRole;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByUserRole(UserRole userRole);
}