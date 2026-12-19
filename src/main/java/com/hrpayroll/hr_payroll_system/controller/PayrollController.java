package com.hrpayroll.hr_payroll_system.controller;

import com.hrpayroll.hr_payroll_system.entity.Payroll;
import com.hrpayroll.hr_payroll_system.repository.EmployeeRepository;
import com.hrpayroll.hr_payroll_system.repository.SalaryStructureRepository;
import com.hrpayroll.hr_payroll_system.service.PayrollService;
import com.hrpayroll.hr_payroll_system.service.CurrentUserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/payroll")
public class PayrollController {

    private final PayrollService payrollService;
    private final EmployeeRepository employeeRepository;
    private final SalaryStructureRepository salaryStructureRepository;
    private final CurrentUserService currentUserService;

    public PayrollController(
            PayrollService payrollService,
            EmployeeRepository employeeRepository,
            SalaryStructureRepository salaryStructureRepository,
            CurrentUserService currentUserService) {
        this.payrollService = payrollService;
        this.employeeRepository = employeeRepository;
        this.salaryStructureRepository = salaryStructureRepository;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public String listPayrolls(Model model) {
        model.addAttribute("payrolls", payrollService.getAllPayrolls());
        return "payroll";
    }

    @GetMapping("/my-payslips")
    public String myPayslips(Model model) {
        Long employeeId = currentUserService.getCurrentEmployeeId();
        model.addAttribute("payrolls", payrollService.getPayrollsByEmployeeId(employeeId));
        return "my-payslips";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("payroll", new Payroll());
        model.addAttribute("employees", employeeRepository.findAll());
        model.addAttribute("salaryStructures", salaryStructureRepository.findAll());
        return "add-payroll";
    }

    @GetMapping("/edit/{id}")
    public String editPayroll(@PathVariable Long id, Model model) {
        Payroll payroll = payrollService.getPayrollById(id)
                .orElseThrow(() -> new RuntimeException("Payroll not found"));

        model.addAttribute("payroll", payroll);
        model.addAttribute("employees", employeeRepository.findAll());
        model.addAttribute("salaryStructures", salaryStructureRepository.findAll());

        return "add-payroll";
    }

    @PostMapping("/save")
    public String savePayroll(@ModelAttribute Payroll payroll) {
        payrollService.savePayroll(payroll);
        return "redirect:/payroll";
    }

    @GetMapping("/delete/{id}")
    public String deletePayroll(@PathVariable Long id) {
        payrollService.deletePayroll(id);
        return "redirect:/payroll";
    }
}
