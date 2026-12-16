
package com.linex.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.linex.dto.BranchRegistrationRequest;
import com.linex.dto.BranchResponse;
import com.linex.service.BranchService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/businesses/{businessId}/branches")
@PreAuthorize("hasRole('BUSINESS_OWNER')")
public class BranchController {

    private final BranchService branchService;

    public BranchController(BranchService branchService) {
        this.branchService = branchService;
    }

    @PostMapping
    public ResponseEntity<BranchResponse> createBranch(
            @PathVariable Long businessId,
            @Valid @RequestBody BranchRegistrationRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        BranchResponse response = branchService.createBranch(
                businessId,
                userDetails.getUsername(),
                request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<BranchResponse>> getBranches(
            @PathVariable Long businessId,
            @AuthenticationPrincipal UserDetails userDetails) {

        List<BranchResponse> branches =
                branchService.getBranches(
                        businessId,
                        userDetails.getUsername());

        return ResponseEntity.ok(branches);
    }
}
