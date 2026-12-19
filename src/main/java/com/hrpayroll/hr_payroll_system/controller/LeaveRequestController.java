package com.hrpayroll.hr_payroll_system.controller;

import com.hrpayroll.hr_payroll_system.entity.LeaveRequest;
import com.hrpayroll.hr_payroll_system.repository.EmployeeRepository;
import com.hrpayroll.hr_payroll_system.service.LeaveRequestService;
import com.hrpayroll.hr_payroll_system.service.CurrentUserService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/leaves")
public class LeaveRequestController {

    private final LeaveRequestService leaveRequestService;
    private final EmployeeRepository employeeRepository;
    private final CurrentUserService currentUserService;

    public LeaveRequestController(
            LeaveRequestService leaveRequestService,
            EmployeeRepository employeeRepository,
            CurrentUserService currentUserService) {
        this.leaveRequestService = leaveRequestService;
        this.employeeRepository = employeeRepository;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public String listLeaves(Model model, Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            model.addAttribute("leaveRequests",
                    leaveRequestService.getAllLeaveRequests());
        } else {
            Long employeeId = currentUserService.getCurrentEmployeeId();
            model.addAttribute("leaveRequests",
                    leaveRequestService.getLeaveRequestsByEmployeeId(employeeId));
        }

        return "leaves";
    }

    @GetMapping("/add")
    public String showAddForm(Model model, Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        model.addAttribute("leaveRequest", new LeaveRequest());
        model.addAttribute("isAdmin", isAdmin);

        if (isAdmin) {
            model.addAttribute("employees", employeeRepository.findAll());
        } else {
            Long employeeId = currentUserService.getCurrentEmployeeId();
            model.addAttribute("employee",
                    employeeRepository.findById(employeeId)
                            .orElseThrow(() ->
                                    new RuntimeException("Employee not found")));
        }

        return "add-leave";
    }

    @PostMapping("/save")
    public String saveLeave(
            @ModelAttribute LeaveRequest leaveRequest,
            Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {
            leaveRequest.setEmployeeId(
                    currentUserService.getCurrentEmployeeId());
        }

        leaveRequestService.saveLeaveRequest(leaveRequest);
        return "redirect:/leaves";
    }

    @GetMapping("/approve/{id}")
    public String approveLeave(@PathVariable Long id) {
        LeaveRequest leave = leaveRequestService
                .getLeaveRequestById(id)
                .orElseThrow(() -> new RuntimeException("Leave not found"));

        leave.setStatus("APPROVED");
        leaveRequestService.saveLeaveRequest(leave);

        return "redirect:/leaves";
    }

    @GetMapping("/reject/{id}")
    public String rejectLeave(@PathVariable Long id) {
        LeaveRequest leave = leaveRequestService
                .getLeaveRequestById(id)
                .orElseThrow(() -> new RuntimeException("Leave not found"));

        leave.setStatus("REJECTED");
        leaveRequestService.saveLeaveRequest(leave);

        return "redirect:/leaves";
    }
}