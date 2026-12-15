package com.hrpayroll.hrpayrollsystem.controller;

import com.hrpayroll.hrpayrollsystem.entity.User;
import com.hrpayroll.hrpayrollsystem.entity.UserRole;
import com.hrpayroll.hrpayrollsystem.repository.UserRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register-admin")
    public ResponseEntity<?> registerAdmin(@RequestBody Map<String, String> request) {

        if (userRepository.existsByUserRole(UserRole.Admin)) {
            return ResponseEntity.badRequest()
                    .body("Admin account already exists!");
        }

        String username = request.get("username");
        String password = request.get("password");
        String confirmPassword = request.get("confirmPassword");

        if (username == null || username.isBlank()
                || password == null || password.length() < 8) {
            return ResponseEntity.badRequest()
                    .body("Username is required and password must contain at least 8 characters.");
        }

        if (!password.equals(confirmPassword)) {
            return ResponseEntity.badRequest()
                    .body("Passwords do not match!");
        }

        if (userRepository.existsByUsername(username)) {
            return ResponseEntity.badRequest()
                    .body("Username already exists!");
        }

        User admin = new User();
        admin.setUsername(username);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setUserRole(UserRole.Admin);

        userRepository.save(admin);

        return ResponseEntity.ok("Admin registered successfully!");
    }
}