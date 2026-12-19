package com.hrpayroll.hr_payroll_system.controller;

import com.hrpayroll.hr_payroll_system.entity.Attendance;
import com.hrpayroll.hr_payroll_system.repository.EmployeeRepository;
import com.hrpayroll.hr_payroll_system.service.AttendanceService;
import com.hrpayroll.hr_payroll_system.service.CurrentUserService;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final EmployeeRepository employeeRepository;
    private final CurrentUserService currentUserService;

    public AttendanceController(
            AttendanceService attendanceService,
            EmployeeRepository employeeRepository,
            CurrentUserService currentUserService) {
        this.attendanceService = attendanceService;
        this.employeeRepository = employeeRepository;
        this.currentUserService = currentUserService;
    }

    @GetMapping
    public String listAttendance(Model model, Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            model.addAttribute("attendanceList",
                    attendanceService.getAllAttendance());
        } else {
            Long employeeId = currentUserService.getCurrentEmployeeId();

            model.addAttribute("attendanceList",
                    attendanceService.getAttendanceByEmployeeId(employeeId));
        }

        return "attendance";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("attendance", new Attendance());
        model.addAttribute("employees", employeeRepository.findAll());
        return "add-attendance";
    }

    @PostMapping("/save")
    public String saveAttendance(@ModelAttribute Attendance attendance) {
        attendanceService.saveAttendance(attendance);
        return "redirect:/attendance";
    }

    @GetMapping("/edit/{id}")
    public String editAttendance(@PathVariable Long id, Model model) {

        Attendance attendance = attendanceService
                .getAttendanceById(id)
                .orElseThrow(() ->
                        new RuntimeException("Attendance not found"));

        model.addAttribute("attendance", attendance);
        model.addAttribute("employees", employeeRepository.findAll());

        return "add-attendance";
    }

    @GetMapping("/delete/{id}")
    public String deleteAttendance(@PathVariable Long id) {
        attendanceService.deleteAttendance(id);
        return "redirect:/attendance";
    }
}