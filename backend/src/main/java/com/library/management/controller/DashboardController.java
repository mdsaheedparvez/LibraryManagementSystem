package com.library.management.controller;

import com.library.management.dto.response.ApiResponse;
import com.library.management.dto.response.DashboardResponse;
import com.library.management.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "Dashboard", description = "Dashboard analytics APIs")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    @Operation(summary = "Get dashboard data", description = "Get all dashboard statistics and analytics")
    public ResponseEntity<ApiResponse<DashboardResponse>> getDashboardData() {
        DashboardResponse dashboardData = dashboardService.getDashboardData();
        return ResponseEntity.ok(ApiResponse.success(dashboardData));
    }
}
