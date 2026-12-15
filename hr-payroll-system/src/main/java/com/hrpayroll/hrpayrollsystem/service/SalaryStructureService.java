package com.hrpayroll.hrpayrollsystem.service;

import com.hrpayroll.hrpayrollsystem.entity.SalaryStructure;
import com.hrpayroll.hrpayrollsystem.repository.SalaryStructureRepository;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SalaryStructureService {

    private final SalaryStructureRepository salaryStructureRepository;

    public SalaryStructureService(SalaryStructureRepository salaryStructureRepository) {
        this.salaryStructureRepository = salaryStructureRepository;
    }

    // Add Salary Structure
    public SalaryStructure addSalaryStructure(SalaryStructure salaryStructure) {
        return salaryStructureRepository.save(salaryStructure);
    }

    // Get All Salary Structures
    public List<SalaryStructure> getAllSalaryStructures() {
        return salaryStructureRepository.findAll();
    }

    // Get Salary Structure By ID
    public SalaryStructure getSalaryStructureById(Integer id) {
        return salaryStructureRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Salary Structure not found"));
    }

    // Update Salary Structure
    public SalaryStructure updateSalaryStructure(Integer id, SalaryStructure salaryStructure) {
        SalaryStructure existingSalary = getSalaryStructureById(id);

        existingSalary.setEmployeeId(salaryStructure.getEmployeeId());
        existingSalary.setBasicSalary(salaryStructure.getBasicSalary());
        existingSalary.setHra(salaryStructure.getHra());
        existingSalary.setDa(salaryStructure.getDa());
        existingSalary.setOtherAllowances(salaryStructure.getOtherAllowances());
        existingSalary.setEffectiveFrom(salaryStructure.getEffectiveFrom());

        return salaryStructureRepository.save(existingSalary);
    }

    // Delete Salary Structure
    public void deleteSalaryStructure(Integer id) {
        SalaryStructure salaryStructure = getSalaryStructureById(id);
        salaryStructureRepository.delete(salaryStructure);
    }
}