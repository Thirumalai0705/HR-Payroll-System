
package com.hrpayroll.hrpayrollsystem.controller;

import com.hrpayroll.hrpayrollsystem.entity.Payroll;
import com.hrpayroll.hrpayrollsystem.service.PayrollService;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.hrpayroll.hrpayrollsystem.service.PayslipService;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

@RestController
@RequestMapping("/api/payroll")
public class PayrollController {

    private final PayrollService payrollService;
    private final PayslipService payslipService;

    
    public PayrollController(
        PayrollService payrollService,
        PayslipService payslipService) {
            this.payrollService = payrollService;
            this.payslipService = payslipService;
        }

    @PostMapping("/calculate")
    public Payroll calculatePayroll(@RequestBody Payroll payroll) {
        return payrollService.calculatePayroll(payroll);
    }

    @PostMapping
    public Payroll addPayroll(@RequestBody Payroll payroll) {
        return payrollService.addPayroll(payroll);
    }

    @GetMapping
    public List<Payroll> getAllPayrolls() {
        return payrollService.getAllPayrolls();
    }

    @GetMapping("/{id}")
    public Payroll getPayrollById(@PathVariable Integer id) {
        return payrollService.getPayrollById(id);
    }
    @GetMapping("/{id}/payslip")
    public ResponseEntity<byte[]> generatePayslip(@PathVariable Integer id) {
        byte[] pdf = payslipService.generatePayslip(id);
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=payslip_" + id + ".pdf")
            .contentType(MediaType.APPLICATION_PDF)
            .body(pdf);
    }
    @PutMapping("/{id}/approve")
    public Payroll approvePayroll(@PathVariable Integer id) {
        return payrollService.approvePayroll(id);
    }
    @PutMapping("/{id}/reject")
    public Payroll rejectPayroll(
        @PathVariable Integer id,
        @RequestParam String remarks) {
            return payrollService.rejectPayroll(id, remarks);
        }
    @PutMapping("/{id}/pay")
    public Payroll processPayment(
        @PathVariable Integer id) {
            return payrollService.processPayment(id);
        }

    @PutMapping("/{id}")
    public Payroll updatePayroll(
            @PathVariable Integer id,
            @RequestBody Payroll payroll) {
        return payrollService.updatePayroll(id, payroll);
    }

    @DeleteMapping("/{id}")
    public String deletePayroll(@PathVariable Integer id) {
        payrollService.deletePayroll(id);
        return "Payroll deleted successfully!";
    }
}
