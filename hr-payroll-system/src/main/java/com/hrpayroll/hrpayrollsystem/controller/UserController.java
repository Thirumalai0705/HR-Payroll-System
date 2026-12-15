
package com.hrpayroll.hrpayrollsystem.controller;

import com.hrpayroll.hrpayrollsystem.entity.User;
import com.hrpayroll.hrpayrollsystem.entity.UserRole;
import com.hrpayroll.hrpayrollsystem.repository.UserRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserController(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public List<Map<String, Object>> getAllUsers() {
        return userRepository.findAll().stream()
                .map(user -> Map.<String, Object>of(
                        "userId", user.getUserId(),
                        "username", user.getUsername(),
                        "role", user.getUserRole().name(),
                        "employeeId", user.getEmployeeId() == null
                                ? "" : user.getEmployeeId()
                ))
                .toList();
    }

    @PostMapping
    public ResponseEntity<?> createUser(
            @RequestBody Map<String, String> request) {

        String username = request.get("username");
        String password = request.get("password");
        String role = request.get("role");
        String employeeIdText = request.get("employeeId");

        if (username == null || username.isBlank()
                || password == null || password.length() < 8
                || role == null || role.isBlank()) {
            return ResponseEntity.badRequest()
                    .body("Enter username, password (minimum 8 characters) and role.");
        }

        if (userRepository.existsByUsername(username)) {
            return ResponseEntity.badRequest()
                    .body("Username already exists!");
        }

        UserRole userRole;

        try {
            userRole = UserRole.valueOf(role);
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body("Invalid role!");
        }

        if (userRole == UserRole.Admin) {
            return ResponseEntity.badRequest()
                    .body("Admin account is created only during initial setup.");
        }

        Integer employeeId = null;

        if (userRole == UserRole.Employee || userRole == UserRole.Manager) {
            try {
                employeeId = Integer.parseInt(employeeIdText);
            } catch (Exception exception) {
                return ResponseEntity.badRequest()
                        .body("Valid Employee ID is required for this role.");
            }
        }

        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setUserRole(userRole);
        user.setEmployeeId(employeeId);

        userRepository.save(user);

        return ResponseEntity.ok("User created successfully!");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Integer id) {

        if (!userRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        User user = userRepository.findById(id).orElseThrow();

        if (user.getUserRole() == UserRole.Admin) {
            return ResponseEntity.badRequest()
                    .body("Admin account cannot be deleted here.");
        }

        userRepository.deleteById(id);

        return ResponseEntity.ok("User deleted successfully!");
    }
}
