
package com.linex.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.linex.dto.QueueManagementResponse;
import com.linex.service.QueueDashboardService;

@RestController
@RequestMapping("/api/businesses/{branchId}/queue")
@PreAuthorize("hasRole('BUSINESS_OWNER')")
public class QueueDashboardController {

    private final QueueDashboardService dashboardService;

    public QueueDashboardController(
            QueueDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/waiting")
    public ResponseEntity<List<QueueManagementResponse>> getWaitingQueue(
            @PathVariable Long branchId,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(
                dashboardService.getWaitingQueue(
                        branchId, userDetails.getUsername()));
    }

    @GetMapping("/active")
    public ResponseEntity<List<QueueManagementResponse>> getActiveQueue(
            @PathVariable Long branchId,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(
                dashboardService.getActiveQueue(
                        branchId, userDetails.getUsername()));
    }
}
