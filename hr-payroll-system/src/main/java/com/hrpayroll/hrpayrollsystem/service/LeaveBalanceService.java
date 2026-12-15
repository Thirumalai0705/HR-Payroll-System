package com.hrpayroll.hrpayrollsystem.service;

import com.hrpayroll.hrpayrollsystem.entity.LeaveBalance;
import com.hrpayroll.hrpayrollsystem.repository.LeaveBalanceRepository;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class LeaveBalanceService {

    private final LeaveBalanceRepository leaveBalanceRepository;

    public LeaveBalanceService(LeaveBalanceRepository leaveBalanceRepository) {
        this.leaveBalanceRepository = leaveBalanceRepository;
    }

    public LeaveBalance addLeaveBalance(LeaveBalance leaveBalance) {
        return leaveBalanceRepository.save(leaveBalance);
    }

    public List<LeaveBalance> getAllLeaveBalances() {
        return leaveBalanceRepository.findAll();
    }

    public LeaveBalance getLeaveBalanceById(Integer id) {
        return leaveBalanceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Leave Balance not found"));
    }

    public LeaveBalance updateLeaveBalance(Integer id, LeaveBalance leaveBalance) {
        LeaveBalance existingBalance = getLeaveBalanceById(id);

        existingBalance.setEmployeeId(leaveBalance.getEmployeeId());
        existingBalance.setLeaveType(leaveBalance.getLeaveType());
        existingBalance.setTotalLeaves(leaveBalance.getTotalLeaves());
        existingBalance.setUsedLeaves(leaveBalance.getUsedLeaves());
        existingBalance.setRemainingLeaves(leaveBalance.getRemainingLeaves());

        return leaveBalanceRepository.save(existingBalance);
    }

    public void deleteLeaveBalance(Integer id) {
        LeaveBalance leaveBalance = getLeaveBalanceById(id);
        leaveBalanceRepository.delete(leaveBalance);
    }
}