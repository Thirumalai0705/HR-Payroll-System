package com.hrpayroll.hr_payroll_system.controller;

import com.hrpayroll.hr_payroll_system.entity.Employee;
import com.hrpayroll.hr_payroll_system.service.EmployeeService;
import com.hrpayroll.hr_payroll_system.service.CurrentUserService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final CurrentUserService currentUserService;

    public EmployeeController(
            EmployeeService employeeService,
            CurrentUserService currentUserService) {
        this.employeeService = employeeService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/my-profile")
    public String myProfile(Model model) {
        Long employeeId = currentUserService.getCurrentEmployeeId();

        Employee employee = employeeService.getEmployeeById(employeeId)
                .orElseThrow(() ->
                        new RuntimeException("Employee not found"));

        model.addAttribute("employee", employee);
        return "employee-profile";
    }

    @GetMapping
    public String listEmployees(Model model) {
        model.addAttribute("employees",
                employeeService.getAllEmployees());
        return "employees";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("employee", new Employee());
        return "add-employee";
    }

    @PostMapping("/save")
    public String saveEmployee(@ModelAttribute Employee employee) {
        employeeService.saveEmployee(employee);
        return "redirect:/employees";
    }

    @GetMapping("/edit/{id}")
    public String editEmployee(@PathVariable Long id, Model model) {
        Employee employee = employeeService.getEmployeeById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        model.addAttribute("employee", employee);
        return "add-employee";
    }

    @GetMapping("/delete/{id}")
    public String deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return "redirect:/employees";
    }
}