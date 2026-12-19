package com.hrpayroll.hr_payroll_system.service;

import com.hrpayroll.hr_payroll_system.entity.SalaryStructure;
import com.hrpayroll.hr_payroll_system.repository.SalaryStructureRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SalaryStructureService {

    private final SalaryStructureRepository repository;

    public SalaryStructureService(SalaryStructureRepository repository) {
        this.repository = repository;
    }

    public List<SalaryStructure> getAllSalaryStructures() {
        return repository.findAll();
    }

    public Optional<SalaryStructure> getSalaryStructureById(Long id) {
        return repository.findById(id);
    }

    public SalaryStructure saveSalaryStructure(SalaryStructure salaryStructure) {
        return repository.save(salaryStructure);
    }

    public void deleteSalaryStructure(Long id) {
        repository.deleteById(id);
    }
}
