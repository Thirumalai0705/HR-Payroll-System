
package com.hrpayroll.hrpayrollsystem.service;

import com.hrpayroll.hrpayrollsystem.entity.Payroll;
import com.hrpayroll.hrpayrollsystem.entity.Attendance;
import com.hrpayroll.hrpayrollsystem.entity.AttendanceStatus;
import com.hrpayroll.hrpayrollsystem.entity.SalaryStructure;

import com.hrpayroll.hrpayrollsystem.repository.PayrollRepository;
import com.hrpayroll.hrpayrollsystem.repository.AttendanceRepository;
import com.hrpayroll.hrpayrollsystem.repository.SalaryStructureRepository;
import com.hrpayroll.hrpayrollsystem.entity.LeaveRequest;
import com.hrpayroll.hrpayrollsystem.repository.LeaveRequestRepository;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.LocalDate;

@Service
public class PayrollService {

    private final PayrollRepository payrollRepository;
    private final AttendanceRepository attendanceRepository;
    private final SalaryStructureRepository salaryStructureRepository;
    private final LeaveRequestRepository leaveRequestRepository;

    public PayrollService(
        PayrollRepository payrollRepository,
        AttendanceRepository attendanceRepository,
        SalaryStructureRepository salaryStructureRepository,
        LeaveRequestRepository leaveRequestRepository) {

    this.payrollRepository = payrollRepository;
    this.attendanceRepository = attendanceRepository;
    this.salaryStructureRepository = salaryStructureRepository;
    this.leaveRequestRepository = leaveRequestRepository;
}

    public Payroll calculatePayroll(Payroll payroll) {

        // Get selected payroll month
        YearMonth month = YearMonth.parse(payroll.getPayrollMonth());

        LocalDate startDate = month.atDay(1);
        LocalDate endDate = month.atEndOfMonth();

        // Calculate Monday-Friday working days
        int workingDays = 0;

        for (LocalDate date = startDate;
             !date.isAfter(endDate);
             date = date.plusDays(1)) {

            if (date.getDayOfWeek().getValue() <= 5) {
                workingDays++;
            }
        }

        // Fetch employee salary structure
        SalaryStructure salary = salaryStructureRepository
                .findFirstByEmployeeIdOrderByEffectiveFromDesc(
                        payroll.getEmployeeId())
                .orElseThrow(() ->
                        new RuntimeException("Salary structure not found"));

        // Fetch attendance records
        List<Attendance> attendanceList =
                attendanceRepository
                .findByEmployeeIdAndAttendanceDateBetween(
                        payroll.getEmployeeId(),
                        startDate,
                        endDate);
        // Fetch approved leave requests
        List<LeaveRequest> approvedLeaves =
                leaveRequestRepository
                .findByEmployeeIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                    payroll.getEmployeeId(),
                    "Approved",
                    endDate,
                    startDate);                

        // Count full present days
        BigDecimal presentDays = BigDecimal.ZERO;
        for (Attendance attendance : attendanceList) {
            if (attendance.getStatus() == AttendanceStatus.Present ||
            attendance.getStatus() == AttendanceStatus.Work_From_Home) {
                presentDays = presentDays.add(BigDecimal.ONE);
            } else if (attendance.getStatus() == AttendanceStatus.Half_Day) {
                presentDays = presentDays.add(new BigDecimal("0.5"));
            }
        }
        // Store attendance dates to avoid duplicate counting
        Set<LocalDate> attendanceDates = new HashSet<>();
        for (Attendance attendance : attendanceList) {
            if (attendance.getStatus() == AttendanceStatus.Present ||
                attendance.getStatus() == AttendanceStatus.Work_From_Home ||
                attendance.getStatus() == AttendanceStatus.Half_Day) {
                attendanceDates.add(attendance.getAttendanceDate());
            }
        }
        // Count approved paid leave days
        for (LeaveRequest leave : approvedLeaves) {
            LocalDate leaveStart = leave.getStartDate().isBefore(startDate)
                    ? startDate : leave.getStartDate();
            LocalDate leaveEnd = leave.getEndDate().isAfter(endDate)
                    ? endDate : leave.getEndDate();
            for (LocalDate date = leaveStart;
                !date.isAfter(leaveEnd);
                date = date.plusDays(1)) {
                if (date.getDayOfWeek().getValue() <= 5 &&
                    !attendanceDates.contains(date)) {
                        presentDays = presentDays.add(BigDecimal.ONE);
                        attendanceDates.add(date);
                }
            }
        }

        // Calculate allowances
        BigDecimal allowances = salary.getHra()
                .add(salary.getDa())
                .add(salary.getOtherAllowances());

        // Calculate monthly salary
        BigDecimal monthlySalary = salary.getBasicSalary()
                .add(allowances);

        // Calculate proportionate salary
        BigDecimal netSalary = monthlySalary
                .multiply(presentDays)
                .divide(BigDecimal.valueOf(workingDays), 2,
                        RoundingMode.HALF_UP);

        // Add overtime
        BigDecimal overtime = payroll.getOvertimeAmount() == null
                ? BigDecimal.ZERO
                : payroll.getOvertimeAmount();

        netSalary = netSalary.add(overtime);

        // Subtract deductions
        BigDecimal deductions = payroll.getDeductions() == null
                ? BigDecimal.ZERO
                : payroll.getDeductions();

        netSalary = netSalary.subtract(deductions);

        // Set calculated values
        payroll.setWorkingDays(workingDays);
        payroll.setPresentDays(presentDays);
        payroll.setBasicSalary(salary.getBasicSalary());
        payroll.setAllowances(allowances);
        payroll.setOvertimeAmount(overtime);
        payroll.setDeductions(deductions);
        payroll.setNetSalary(netSalary);

        payroll.setApprovalStatus("Pending");
        payroll.setPaymentStatus("Pending");

        return payrollRepository.save(payroll);
    }

    public Payroll addPayroll(Payroll payroll) {
        return payrollRepository.save(payroll);
    }

    public List<Payroll> getAllPayrolls() {
        return payrollRepository.findAll();
    }

    public Payroll getPayrollById(Integer id) {
        return payrollRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Payroll not found"));
    }
    public Payroll approvePayroll(Integer id) {
        Payroll payroll = getPayrollById(id);
        if (!"Pending".equals(payroll.getApprovalStatus())) {
            throw new RuntimeException("Payroll is not in Pending status");
        }
        payroll.setApprovalStatus("Approved");
        return payrollRepository.save(payroll);
    }
    public Payroll rejectPayroll(Integer id, String remarks) {
        Payroll payroll = getPayrollById(id);
        if (!"Pending".equals(payroll.getApprovalStatus())) {
            throw new RuntimeException("Payroll is not in Pending status");
        }
        payroll.setApprovalStatus("Rejected");
        return payrollRepository.save(payroll);
    }
    public Payroll processPayment(Integer id) {
        Payroll payroll = getPayrollById(id);
        if (!"Approved".equals(payroll.getApprovalStatus())) {
            throw new RuntimeException("Only approved payroll can be paid");
        }
        if ("Paid".equals(payroll.getPaymentStatus())) {
            throw new RuntimeException("Payroll payment already completed");
        }
        payroll.setPaymentStatus("Paid");
        return payrollRepository.save(payroll);
    }

    public Payroll updatePayroll(Integer id, Payroll payroll) {

        Payroll existingPayroll = getPayrollById(id);

        existingPayroll.setEmployeeId(payroll.getEmployeeId());
        existingPayroll.setPayrollMonth(payroll.getPayrollMonth());
        existingPayroll.setWorkingDays(payroll.getWorkingDays());
        existingPayroll.setPresentDays(payroll.getPresentDays());
        existingPayroll.setOvertimeAmount(payroll.getOvertimeAmount());
        existingPayroll.setBasicSalary(payroll.getBasicSalary());
        existingPayroll.setAllowances(payroll.getAllowances());
        existingPayroll.setDeductions(payroll.getDeductions());
        existingPayroll.setNetSalary(payroll.getNetSalary());
        existingPayroll.setApprovalStatus(payroll.getApprovalStatus());
        existingPayroll.setPaymentStatus(payroll.getPaymentStatus());

        return payrollRepository.save(existingPayroll);
    }

    public void deletePayroll(Integer id) {
        Payroll payroll = getPayrollById(id);
        payrollRepository.delete(payroll);
    }
}
