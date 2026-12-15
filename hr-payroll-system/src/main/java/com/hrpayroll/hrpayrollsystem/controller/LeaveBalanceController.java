package com.hrpayroll.hrpayrollsystem.controller;

import com.hrpayroll.hrpayrollsystem.entity.LeaveBalance;
import com.hrpayroll.hrpayrollsystem.service.LeaveBalanceService;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/leave-balances")
public class LeaveBalanceController {

    private final LeaveBalanceService leaveBalanceService;

    public LeaveBalanceController(LeaveBalanceService leaveBalanceService) {
        this.leaveBalanceService = leaveBalanceService;
    }

    @PostMapping
    public LeaveBalance addLeaveBalance(@RequestBody LeaveBalance leaveBalance) {
        return leaveBalanceService.addLeaveBalance(leaveBalance);
    }

    @GetMapping
    public List<LeaveBalance> getAllLeaveBalances() {
        return leaveBalanceService.getAllLeaveBalances();
    }

    @GetMapping("/{id}")
    public LeaveBalance getLeaveBalanceById(@PathVariable Integer id) {
        return leaveBalanceService.getLeaveBalanceById(id);
    }

    @PutMapping("/{id}")
    public LeaveBalance updateLeaveBalance(
            @PathVariable Integer id,
            @RequestBody LeaveBalance leaveBalance) {
        return leaveBalanceService.updateLeaveBalance(id, leaveBalance);
    }

    @DeleteMapping("/{id}")
    public String deleteLeaveBalance(@PathVariable Integer id) {
        leaveBalanceService.deleteLeaveBalance(id);
        return "Leave Balance deleted successfully!";
    }
}