package com.hrpayroll.hrpayrollsystem.controller;

import com.hrpayroll.hrpayrollsystem.entity.Leave;
import com.hrpayroll.hrpayrollsystem.service.LeaveService;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/leaves")
public class LeaveController {

    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    // Add Leave
    @PostMapping
    public Leave addLeave(@RequestBody Leave leave) {
        return leaveService.addLeave(leave);
    }

    // View All Leaves
    @GetMapping
    public List<Leave> getAllLeaves() {
        return leaveService.getAllLeaves();
    }

    // View Leave By ID
    @GetMapping("/{id}")
    public Leave getLeaveById(@PathVariable Integer id) {
        return leaveService.getLeaveById(id);
    }

    // Update Leave
    @PutMapping("/{id}")
    public Leave updateLeave(@PathVariable Integer id, @RequestBody Leave leave) {
        return leaveService.updateLeave(id, leave);
    }

    // Delete Leave
    @DeleteMapping("/{id}")
    public String deleteLeave(@PathVariable Integer id) {
        leaveService.deleteLeave(id);
        return "Leave deleted successfully!";
    }

    // View Leaves By Employee ID
    @GetMapping("/employee/{employeeId}")
    public List<Leave> getLeavesByEmployee(@PathVariable Integer employeeId) {
        return leaveService.getLeavesByEmployee(employeeId);
    }

    // View Leaves By Status
    @GetMapping("/status/{status}")
    public List<Leave> getLeavesByStatus(@PathVariable String status) {
        return leaveService.getLeavesByStatus(status);
    }
}