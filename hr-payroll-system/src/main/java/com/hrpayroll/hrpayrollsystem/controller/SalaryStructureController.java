package com.hrpayroll.hrpayrollsystem.controller;

import com.hrpayroll.hrpayrollsystem.entity.SalaryStructure;
import com.hrpayroll.hrpayrollsystem.service.SalaryStructureService;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/salary-structures")
public class SalaryStructureController {

    private final SalaryStructureService salaryStructureService;

    public SalaryStructureController(SalaryStructureService salaryStructureService) {
        this.salaryStructureService = salaryStructureService;
    }

    @PostMapping
    public SalaryStructure addSalaryStructure(@RequestBody SalaryStructure salaryStructure) {
        return salaryStructureService.addSalaryStructure(salaryStructure);
    }

    @GetMapping
    public List<SalaryStructure> getAllSalaryStructures() {
        return salaryStructureService.getAllSalaryStructures();
    }

    @GetMapping("/{id}")
    public SalaryStructure getSalaryStructureById(@PathVariable Integer id) {
        return salaryStructureService.getSalaryStructureById(id);
    }

    @PutMapping("/{id}")
    public SalaryStructure updateSalaryStructure(
            @PathVariable Integer id,
            @RequestBody SalaryStructure salaryStructure) {
        return salaryStructureService.updateSalaryStructure(id, salaryStructure);
    }

    @DeleteMapping("/{id}")
    public String deleteSalaryStructure(@PathVariable Integer id) {
        salaryStructureService.deleteSalaryStructure(id);
        return "Salary Structure deleted successfully!";
    }
}