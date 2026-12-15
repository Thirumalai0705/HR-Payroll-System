
package com.hrpayroll.hrpayrollsystem.controller;

import com.hrpayroll.hrpayrollsystem.entity.Employee;
import com.hrpayroll.hrpayrollsystem.service.EmployeeService;
import com.hrpayroll.hrpayrollsystem.dto.EmployeeCreateRequest;
import java.util.Map;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // Add Employee
    @PostMapping
public Map<String, Object> addEmployee(
        @RequestBody EmployeeCreateRequest request) {
    return employeeService.addEmployeeWithUser(request);
}

    // View All Employees
    @GetMapping
    public List<Employee> getAllEmployees() {
        return employeeService.getAllEmployees();
    }

    // View Employee By ID
    @GetMapping("/{id}")
    public Employee getEmployeeById(@PathVariable Integer id) {
        return employeeService.getEmployeeById(id);
    }

    // Update Employee
    @PutMapping("/{id}")
    public Employee updateEmployee(
            @PathVariable Integer id,
            @RequestBody Employee employee) {
        return employeeService.updateEmployee(id, employee);
    }

    // Delete Employee
    @DeleteMapping("/{id}")
    public String deleteEmployee(@PathVariable Integer id) {
        employeeService.deleteEmployee(id);
        return "Employee deleted successfully!";
    }
}
