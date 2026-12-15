
package com.hrpayroll.hrpayrollsystem.service;

import com.hrpayroll.hrpayrollsystem.entity.Employee;
import com.hrpayroll.hrpayrollsystem.repository.EmployeeRepository;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    // Add Employee
    public Employee addEmployee(Employee employee) {
        return employeeRepository.save(employee);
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
