
package com.linex.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.linex.dto.BusinessRegistrationRequest;
import com.linex.dto.BusinessResponse;
import com.linex.service.BusinessService;

@RestController
@RequestMapping("/api/businesses")
public class BusinessController {

    private final BusinessService businessService;

    public BusinessController(
            BusinessService businessService) {

        this.businessService = businessService;
    }

    @PostMapping("/register")
    public ResponseEntity<BusinessResponse> registerBusiness(
            @Valid @RequestBody BusinessRegistrationRequest request) {

        BusinessResponse response =
                businessService.registerBusiness(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
