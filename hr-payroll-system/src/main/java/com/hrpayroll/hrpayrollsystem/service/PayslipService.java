package com.hrpayroll.hrpayrollsystem.service;

import com.hrpayroll.hrpayrollsystem.entity.Payroll;
import com.hrpayroll.hrpayrollsystem.repository.PayrollRepository;

import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Element;
import com.lowagie.text.pdf.PdfWriter;

import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;

@Service
public class PayslipService {

    private final PayrollRepository payrollRepository;

    public PayslipService(PayrollRepository payrollRepository) {
        this.payrollRepository = payrollRepository;
    }

    public byte[] generatePayslip(Integer id) {

        Payroll payroll = payrollRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Payroll not found"));

        try {
            ByteArrayOutputStream outputStream =
                    new ByteArrayOutputStream();

            Document document = new Document();

            PdfWriter.getInstance(document, outputStream);

            document.open();

            Font titleFont = FontFactory.getFont(
                    FontFactory.HELVETICA_BOLD, 20);

            Font normalFont = FontFactory.getFont(
                    FontFactory.HELVETICA, 12);

            Paragraph title = new Paragraph(
                    "EMPLOYEE PAYSLIP", titleFont);

            title.setAlignment(Element.ALIGN_CENTER);

            document.add(title);
            document.add(new Paragraph(" "));

            document.add(new Paragraph(
                    "Payroll ID: " + payroll.getPayrollId(),
                    normalFont));

            document.add(new Paragraph(
                    "Employee ID: " + payroll.getEmployeeId(),
                    normalFont));

            document.add(new Paragraph(
                    "Payroll Month: " + payroll.getPayrollMonth(),
                    normalFont));

            document.add(new Paragraph(" "));

            document.add(new Paragraph(
                    "Basic Salary: Rs. " + payroll.getBasicSalary(),
                    normalFont));

            document.add(new Paragraph(
                    "Allowances: Rs. " + payroll.getAllowances(),
                    normalFont));

            document.add(new Paragraph(
                    "Overtime: Rs. " + payroll.getOvertimeAmount(),
                    normalFont));

            document.add(new Paragraph(
                    "Deductions: Rs. " + payroll.getDeductions(),
                    normalFont));

            document.add(new Paragraph(" "));

            document.add(new Paragraph(
                    "Net Salary: Rs. " + payroll.getNetSalary(),
                    titleFont));

            document.add(new Paragraph(
                    "Approval Status: " + payroll.getApprovalStatus(),
                    normalFont));

            document.add(new Paragraph(
                    "Payment Status: " + payroll.getPaymentStatus(),
                    normalFont));

            document.close();

            return outputStream.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException(
                    "Payslip generation failed", e);
        }
    }
}