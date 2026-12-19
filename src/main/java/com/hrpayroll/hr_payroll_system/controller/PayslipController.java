package com.hrpayroll.hr_payroll_system.controller;

import com.hrpayroll.hr_payroll_system.entity.Employee;
import com.hrpayroll.hr_payroll_system.entity.Payroll;
import com.hrpayroll.hr_payroll_system.repository.EmployeeRepository;
import com.hrpayroll.hr_payroll_system.service.PayrollService;
import com.hrpayroll.hr_payroll_system.service.CurrentUserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.AccessDeniedException;
import com.lowagie.text.Document;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Element;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Controller
@RequestMapping("/payroll")
public class PayslipController {

    private final PayrollService payrollService;
    private final EmployeeRepository employeeRepository;
    private final CurrentUserService currentUserService;

    public PayslipController(
            PayrollService payrollService,
            EmployeeRepository employeeRepository,
            CurrentUserService currentUserService) {
        this.payrollService = payrollService;
        this.employeeRepository = employeeRepository;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/payslip/{id}")
    public void downloadPayslip(
            @PathVariable Long id,
            HttpServletResponse response,
            Authentication authentication) throws IOException {

        Payroll payroll = payrollService.getPayrollById(id)
                .orElseThrow(() -> new RuntimeException("Payroll not found"));

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin && !payroll.getEmployeeId().equals(
                currentUserService.getCurrentEmployeeId())) {
            throw new AccessDeniedException("You cannot access another employee payslip");
        }

        Employee employee = employeeRepository.findById(payroll.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        response.setContentType("application/pdf");
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=payslip-" + id + ".pdf");

        try {
            Document document = new Document();
            PdfWriter.getInstance(document, response.getOutputStream());
            document.open();

            Font titleFont = FontFactory.getFont(
                    FontFactory.HELVETICA_BOLD, 20, new Color(30, 64, 175));
            Font headingFont = FontFactory.getFont(
                    FontFactory.HELVETICA_BOLD, 12);
            Font normalFont = FontFactory.getFont(
                    FontFactory.HELVETICA, 11);

            Paragraph title = new Paragraph("EMPLOYEE PAYSLIP", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph(" "));

            document.add(new Paragraph("Employee Details", headingFont));

            PdfPTable employeeTable = new PdfPTable(2);
            employeeTable.setWidthPercentage(100);
            employeeTable.addCell(new Phrase("Employee Name", headingFont));
            employeeTable.addCell(new Phrase(employee.getEmployeeName(), normalFont));
            employeeTable.addCell(new Phrase("Employee Code", headingFont));
            employeeTable.addCell(new Phrase(employee.getEmployeeCode(), normalFont));
            employeeTable.addCell(new Phrase("Email", headingFont));
            employeeTable.addCell(new Phrase(employee.getEmail(), normalFont));
            employeeTable.addCell(new Phrase("Designation", headingFont));
            employeeTable.addCell(new Phrase(
                    employee.getDesignation() == null ? "-" : employee.getDesignation(),
                    normalFont));
            employeeTable.addCell(new Phrase("Payroll Month", headingFont));
            employeeTable.addCell(new Phrase(payroll.getPayrollMonth(), normalFont));
            document.add(employeeTable);

            document.add(new Paragraph(" "));
            document.add(new Paragraph("Salary Details", headingFont));

            PdfPTable salaryTable = new PdfPTable(2);
            salaryTable.setWidthPercentage(100);

            addRow(salaryTable, "Basic Salary", payroll.getBasicSalary(), headingFont, normalFont);
            addRow(salaryTable, "Allowances", payroll.getAllowances(), headingFont, normalFont);
            addRow(salaryTable, "Overtime Amount", payroll.getOvertimeAmount(), headingFont, normalFont);
            addRow(salaryTable, "Gross Salary", payroll.getGrossSalary(), headingFont, normalFont);
            addRow(salaryTable, "Deductions", payroll.getTotalDeductions(), headingFont, normalFont);
            addRow(salaryTable, "Net Salary", payroll.getNetSalary(), headingFont, normalFont);

            document.add(salaryTable);
            document.add(new Paragraph(" "));
            document.add(new Paragraph(
                    "Payment Status: " +
                    (payroll.getPaymentStatus() == null ? "PENDING" : payroll.getPaymentStatus()),
                    headingFont));
            document.add(new Paragraph(
                    "Approval Status: " +
                    (payroll.getApprovalStatus() == null ? "PENDING" : payroll.getApprovalStatus()),
                    normalFont));

            document.add(new Paragraph(" "));
            Paragraph footer = new Paragraph("This is a computer-generated payslip.",
                    normalFont);
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);

            document.close();
        } catch (Exception e) {
            throw new IOException("Unable to generate payslip PDF", e);
        }
    }

    private void addRow(
            PdfPTable table,
            String label,
            java.math.BigDecimal amount,
            Font headingFont,
            Font normalFont) {

        table.addCell(new Phrase(label, headingFont));
        table.addCell(new Phrase(
                amount == null ? "0.00" : amount.toPlainString(),
                normalFont));
    }
}