
package com.hrpayroll.hrpayrollsystem.service;

import com.hrpayroll.hrpayrollsystem.entity.Employee;
import com.hrpayroll.hrpayrollsystem.repository.EmployeeRepository;
import com.hrpayroll.hrpayrollsystem.entity.User;
import com.hrpayroll.hrpayrollsystem.entity.UserRole;
import com.hrpayroll.hrpayrollsystem.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
import com.hrpayroll.hrpayrollsystem.dto.EmployeeCreateRequest;
import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
private final UserRepository userRepository;
private final PasswordEncoder passwordEncoder;

public EmployeeService(
        EmployeeRepository employeeRepository,
        UserRepository userRepository,
        PasswordEncoder passwordEncoder) {

    this.employeeRepository = employeeRepository;
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
}

    // Add Employee
    public Employee addEmployee(Employee employee) {
        return employeeRepository.save(employee);
    }
// Add Employee and Create Login Account
@Transactional
public Map<String, Object> addEmployeeWithUser(EmployeeCreateRequest request) {

    if (request.getUsername() == null || request.getUsername().isBlank()) {
        throw new RuntimeException("Username is required!");
    }

    if (userRepository.existsByUsername(request.getUsername())) {
        throw new RuntimeException("Username already exists!");
    }

    if (userRepository.existsByEmail(request.getEmail())) {
        throw new RuntimeException("Email already has a login account!");
    }

    // Save employee details
    Employee employee = new Employee();

    employee.setEmployeeName(request.getEmployeeName());
    employee.setEmail(request.getEmail());
    employee.setPhone(request.getPhone());
    employee.setGender(request.getGender());
    employee.setDateOfJoining(request.getDateOfJoining());
    employee.setDepartmentId(request.getDepartmentId());
    employee.setJobRole(request.getJobRole());

    Employee savedEmployee = employeeRepository.save(employee);

    // Generate temporary password
    byte[] randomBytes = new byte[12];
    new SecureRandom().nextBytes(randomBytes);

    String temporaryPassword = Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(randomBytes);

    // Create employee login account
    User user = new User();

    user.setUsername(request.getUsername());
    user.setEmail(request.getEmail());
    user.setPasswordHash(passwordEncoder.encode(temporaryPassword));
    user.setUserRole(UserRole.Employee);
    user.setEmployeeId(savedEmployee.getEmployeeId());

    userRepository.save(user);

    // Return credentials to Admin once
    Map<String, Object> response = new LinkedHashMap<>();

    response.put("message", "Employee and login account created successfully!");
    response.put("employee", savedEmployee);
    response.put("username", request.getUsername());
    response.put("temporaryPassword", temporaryPassword);

    return response;
}

    // View All Employees
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    // View Employee By ID
    public Employee getEmployeeById(Integer id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
    }

    // Update Employee
    public Employee updateEmployee(Integer id, Employee employee) {
        Employee existingEmployee = getEmployeeById(id);

        existingEmployee.setEmployeeName(employee.getEmployeeName());
        existingEmployee.setEmail(employee.getEmail());
        existingEmployee.setPhone(employee.getPhone());
        existingEmployee.setGender(employee.getGender());
        existingEmployee.setDateOfJoining(employee.getDateOfJoining());
        existingEmployee.setDepartmentId(employee.getDepartmentId());
        existingEmployee.setJobRole(employee.getJobRole());

        return employeeRepository.save(existingEmployee);
    }

    // Delete Employee
    public void deleteEmployee(Integer id) {
        Employee employee = getEmployeeById(id);
        employeeRepository.delete(employee);
    }
}
