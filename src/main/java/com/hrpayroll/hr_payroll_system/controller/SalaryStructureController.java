package com.hrpayroll.hr_payroll_system.controller;

import com.hrpayroll.hr_payroll_system.entity.SalaryStructure;
import com.hrpayroll.hr_payroll_system.repository.EmployeeRepository;
import com.hrpayroll.hr_payroll_system.service.SalaryStructureService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/salary-structures")
public class SalaryStructureController {

    private final SalaryStructureService service;
    private final EmployeeRepository employeeRepository;

    public SalaryStructureController(
            SalaryStructureService service,
            EmployeeRepository employeeRepository) {
        this.service = service;
        this.employeeRepository = employeeRepository;
    }

    @GetMapping
    public String listSalaryStructures(Model model) {
        model.addAttribute("salaryStructures",
                service.getAllSalaryStructures());
        return "salary-structures";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("salaryStructure", new SalaryStructure());
        model.addAttribute("employees", employeeRepository.findAll());
        return "add-salary-structure";
    }

    @PostMapping("/save")
    public String saveSalaryStructure(
            @ModelAttribute SalaryStructure salaryStructure) {
        service.saveSalaryStructure(salaryStructure);
        return "redirect:/salary-structures";
    }
}
