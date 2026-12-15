package com.hrpayroll.hrpayrollsystem.service;

import com.hrpayroll.hrpayrollsystem.entity.Leave;
import com.hrpayroll.hrpayrollsystem.repository.LeaveRepository;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class LeaveService {

    private final LeaveRepository leaveRepository;

    public LeaveService(LeaveRepository leaveRepository) {
        this.leaveRepository = leaveRepository;
    }

    // Add Leave
    public Leave addLeave(Leave leave) {
        leave.setStatus("Pending");
        return leaveRepository.save(leave);
    }

    // View All Leaves
    public List<Leave> getAllLeaves() {
        return leaveRepository.findAll();
    }

    // View Leave By ID
    public Leave getLeaveById(Integer id) {
        return leaveRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave not found"));
    }

    // Update Leave
    public Leave updateLeave(Integer id, Leave leave) {
        Leave existingLeave = getLeaveById(id);

        existingLeave.setEmployeeId(leave.getEmployeeId());
        existingLeave.setLeaveType(leave.getLeaveType());
        existingLeave.setStartDate(leave.getStartDate());
        existingLeave.setEndDate(leave.getEndDate());
        existingLeave.setReason(leave.getReason());
        existingLeave.setStatus(leave.getStatus());

        return leaveRepository.save(existingLeave);
    }

    // Delete Leave
    public void deleteLeave(Integer id) {
        Leave leave = getLeaveById(id);
        leaveRepository.delete(leave);
    }

    // View Leaves By Employee
    public List<Leave> getLeavesByEmployee(Integer employeeId) {
        return leaveRepository.findByEmployeeId(employeeId);
    }

    // View Leaves By Status
    public List<Leave> getLeavesByStatus(String status) {
        return leaveRepository.findByStatus(status);
    }
}