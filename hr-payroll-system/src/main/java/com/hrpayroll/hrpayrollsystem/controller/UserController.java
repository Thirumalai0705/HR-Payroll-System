
package com.hrpayroll.hrpayrollsystem.controller;

import com.hrpayroll.hrpayrollsystem.entity.User;
import com.hrpayroll.hrpayrollsystem.entity.UserRole;
import com.hrpayroll.hrpayrollsystem.repository.UserRepository;
import com.hrpayroll.hrpayrollsystem.repository.EmployeeRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    public UserController(
            UserRepository userRepository,
            EmployeeRepository employeeRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public List<Map<String, Object>> getAllUsers() {
        return userRepository.findAll().stream()
                .map(user -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("userId", user.getUserId());
                    item.put("username", user.getUsername());
                    item.put("role", user.getUserRole().name());
                    item.put("employeeId", user.getEmployeeId() == null
                            ? "" : user.getEmployeeId());
                    return item;
                })
                .toList();
    }

    @PostMapping
    public ResponseEntity<?> createUser(
            @RequestBody Map<String, String> request) {

        String username = request.get("username");
        String role = request.get("role");
        String employeeIdText = request.get("employeeId");

        if (username == null || username.isBlank()|| role == null || role.isBlank()) {
            return ResponseEntity.badRequest()
                    .body("Username and role are required!");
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
                    .body("Admin account cannot be created here.");
        }

        Integer employeeId = null;

        if (userRole == UserRole.Manager
                || userRole == UserRole.Employee) {

            try {
                employeeId = Integer.parseInt(employeeIdText);
            } catch (Exception exception) {
                return ResponseEntity.badRequest()
                        .body("Valid Employee ID is required!");
            }

            if (!employeeRepository.existsById(employeeId)) {
                return ResponseEntity.badRequest()
                        .body("Employee ID does not exist!");
            }

           boolean accountExists = false;

for (User existingUser : userRepository.findAll()) {
    if (employeeId.equals(existingUser.getEmployeeId())) {
        accountExists = true;
        break;
    }
}

if (accountExists) {
    return ResponseEntity.badRequest()
            .body("This employee already has a login account!");
}
        }

        byte[] randomBytes = new byte[12];
        new SecureRandom().nextBytes(randomBytes);

        String temporaryPassword = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(
                passwordEncoder.encode(temporaryPassword));
        user.setUserRole(userRole);
        user.setEmployeeId(employeeId);

        userRepository.save(user);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "User account created successfully!");
        response.put("username", username);
        response.put("role", userRole.name());
        response.put("temporaryPassword", temporaryPassword);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Integer id) {

        if (!userRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        User user = userRepository.findById(id).orElseThrow();

        if (user.getUserRole() == UserRole.Admin) {
            return ResponseEntity.badRequest()
                    .body("Admin account cannot be deleted!");
        }

        userRepository.deleteById(id);

        return ResponseEntity.ok("User deleted successfully!");
    }
}
