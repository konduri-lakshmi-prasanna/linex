
package com.linex.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.linex.dto.BusinessRegistrationRequest;
import com.linex.dto.BusinessResponse;

import com.linex.service.BusinessService;

@RestController
@RequestMapping("/api/businesses")
public class BusinessController {

    private final BusinessService businessService;

    // Constructor injection
    public BusinessController(BusinessService businessService) {
        this.businessService = businessService;
    }

    // Register a new business
    @PreAuthorize("hasRole('BUSINESS_OWNER')")
    @PostMapping("/register")
    public ResponseEntity<BusinessResponse> registerBusiness(

            @Valid @RequestBody BusinessRegistrationRequest request,

            @AuthenticationPrincipal UserDetails userDetails) {

        // Call BusinessService to register the business
        BusinessResponse response =
                businessService.registerBusiness(
                        request,
                        userDetails.getUsername()
                );

        // Return HTTP 201 Created
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
