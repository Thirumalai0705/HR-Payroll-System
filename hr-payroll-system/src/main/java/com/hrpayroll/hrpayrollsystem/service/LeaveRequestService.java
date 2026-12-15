package com.hrpayroll.hrpayrollsystem.service;

import com.hrpayroll.hrpayrollsystem.entity.LeaveRequest;
import com.hrpayroll.hrpayrollsystem.entity.LeaveBalance;
import com.hrpayroll.hrpayrollsystem.repository.LeaveRequestRepository;
import com.hrpayroll.hrpayrollsystem.repository.LeaveBalanceRepository;

import org.springframework.stereotype.Service;
import java.util.List;
import java.time.temporal.ChronoUnit;

@Service
public class LeaveRequestService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;

    public LeaveRequestService(
            LeaveRequestRepository leaveRequestRepository,
            LeaveBalanceRepository leaveBalanceRepository) {
        this.leaveRequestRepository = leaveRequestRepository;
        this.leaveBalanceRepository = leaveBalanceRepository;
    }

    public LeaveRequest applyLeave(LeaveRequest leaveRequest) {

        if (leaveRequest.getStartDate().isAfter(leaveRequest.getEndDate())) {
            throw new RuntimeException("Invalid leave dates");
        }

        leaveRequest.setStatus("Pending");
        return leaveRequestRepository.save(leaveRequest);
    }

    public List<LeaveRequest> getAllLeaveRequests() {
        return leaveRequestRepository.findAll();
    }

    public LeaveRequest getLeaveRequestById(Integer id) {
        return leaveRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave Request not found"));
    }

    public LeaveRequest approveLeave(Integer id, String remarks) {

        LeaveRequest request = getLeaveRequestById(id);

        if (!"Pending".equals(request.getStatus())) {
            throw new RuntimeException("Leave request already processed");
        }

        long days = ChronoUnit.DAYS.between(
                request.getStartDate(), request.getEndDate()) + 1;

        LeaveBalance balance = leaveBalanceRepository.findAll()
                .stream()
                .filter(b -> b.getEmployeeId().equals(request.getEmployeeId())
                        && b.getLeaveType().equalsIgnoreCase(request.getLeaveType()))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Leave balance not found"));

        if (balance.getRemainingLeaves() < days) {
            throw new RuntimeException("Insufficient leave balance");
        }

        balance.setUsedLeaves(balance.getUsedLeaves() + (int) days);
        balance.setRemainingLeaves(balance.getRemainingLeaves() - (int) days);

        leaveBalanceRepository.save(balance);

        request.setStatus("Approved");
        request.setManagerRemarks(remarks);

        return leaveRequestRepository.save(request);
    }

    public LeaveRequest rejectLeave(Integer id, String remarks) {

        LeaveRequest request = getLeaveRequestById(id);

        if (!"Pending".equals(request.getStatus())) {
            throw new RuntimeException("Leave request already processed");
        }

        request.setStatus("Rejected");
        request.setManagerRemarks(remarks);

        return leaveRequestRepository.save(request);
    }
}