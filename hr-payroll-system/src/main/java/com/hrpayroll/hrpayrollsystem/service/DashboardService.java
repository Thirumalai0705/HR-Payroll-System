package com.hrpayroll.hrpayrollsystem.service;

import com.hrpayroll.hrpayrollsystem.repository.EmployeeRepository;
import com.hrpayroll.hrpayrollsystem.repository.DepartmentRepository;
import com.hrpayroll.hrpayrollsystem.repository.LeaveRequestRepository;
import com.hrpayroll.hrpayrollsystem.repository.PayrollRepository;

import com.hrpayroll.hrpayrollsystem.entity.LeaveRequest;
import com.hrpayroll.hrpayrollsystem.entity.Payroll;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class DashboardService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final PayrollRepository payrollRepository;

    public DashboardService(
            EmployeeRepository employeeRepository,
            DepartmentRepository departmentRepository,
            LeaveRequestRepository leaveRequestRepository,
            PayrollRepository payrollRepository) {

        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.leaveRequestRepository = leaveRequestRepository;
        this.payrollRepository = payrollRepository;
    }

    public Map<String, Long> getDashboardSummary() {

        Map<String, Long> summary = new HashMap<>();

        long totalEmployees = employeeRepository.count();
        long totalDepartments = departmentRepository.count();
        long totalPayrolls = payrollRepository.count();

        long pendingLeaves = leaveRequestRepository.findAll()
                .stream()
                .filter(leave -> "Pending".equals(leave.getStatus()))
                .count();

        long pendingPayrolls = payrollRepository.findAll()
                .stream()
                .filter(payroll ->
                        "Pending".equals(payroll.getApprovalStatus()))
                .count();

        long paidPayrolls = payrollRepository.findAll()
                .stream()
                .filter(payroll ->
                        "Paid".equals(payroll.getPaymentStatus()))
                .count();

        summary.put("totalEmployees", totalEmployees);
        summary.put("totalDepartments", totalDepartments);
        summary.put("pendingLeaves", pendingLeaves);
        summary.put("totalPayrolls", totalPayrolls);
        summary.put("pendingPayrolls", pendingPayrolls);
        summary.put("paidPayrolls", paidPayrolls);

        return summary;
    }
}