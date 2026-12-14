
package com.linex.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.linex.dto.BusinessResponse;
import com.linex.service.AdminService;

@RestController
@RequestMapping("/api/admin/businesses")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    // View all pending business registrations
    @GetMapping("/pending")
    public ResponseEntity<List<BusinessResponse>> getPendingBusinesses() {

        List<BusinessResponse> businesses =
                adminService.getPendingBusinesses();

        return ResponseEntity.ok(businesses);
    }

    // Approve a business
    @PatchMapping("/{businessId}/approve")
    public ResponseEntity<BusinessResponse> approveBusiness(
            @PathVariable Long businessId) {

        BusinessResponse response =
                adminService.approveBusiness(businessId);

        return ResponseEntity.ok(response);
    }

    // Reject a business
    @PatchMapping("/{businessId}/reject")
    public ResponseEntity<BusinessResponse> rejectBusiness(
            @PathVariable Long businessId) {

        BusinessResponse response =
                adminService.rejectBusiness(businessId);

        return ResponseEntity.ok(response);
    }

    // Suspend an approved business
    @PatchMapping("/{businessId}/suspend")
    public ResponseEntity<BusinessResponse> suspendBusiness(
            @PathVariable Long businessId) {

        BusinessResponse response =
                adminService.suspendBusiness(businessId);

        return ResponseEntity.ok(response);
    }
}
