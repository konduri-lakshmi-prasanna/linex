
package com.linex.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.linex.dto.BusinessResponse;
import com.linex.dto.BranchResponse;
import com.linex.service.PublicBusinessService;

@RestController
@RequestMapping("/api/public/businesses")
public class PublicBusinessController {

    private final PublicBusinessService publicBusinessService;

    public PublicBusinessController(
            PublicBusinessService publicBusinessService) {

        this.publicBusinessService = publicBusinessService;
    }

    @GetMapping
    public ResponseEntity<List<BusinessResponse>> getApprovedBusinesses() {

        return ResponseEntity.ok(
                publicBusinessService.getApprovedBusinesses());
    }

    @GetMapping("/{businessId}/branches")
    public ResponseEntity<List<BranchResponse>> getBranches(
            @PathVariable Long businessId) {

        return ResponseEntity.ok(
                publicBusinessService.getBusinessBranches(businessId));
    }
}
