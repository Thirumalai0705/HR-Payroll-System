package com.hrpayroll.hrpayrollsystem.controller;

import com.hrpayroll.hrpayrollsystem.service.DashboardService;

import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public Map<String, Long> getDashboardSummary() {
        return dashboardService.getDashboardSummary();
    }
}