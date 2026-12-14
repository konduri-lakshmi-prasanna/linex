
package com.linex.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.http.HttpStatus;
import com.linex.dto.UserResponse;
import jakarta.validation.Valid;
import com.linex.dto.RegisterRequest;
import com.linex.dto.UpdateProfileRequest;
import com.linex.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public String registerUser(
            @Valid @RequestBody RegisterRequest request) {

        return userService.registerUser(request);
    }
    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMyProfile(
            @AuthenticationPrincipal UserDetails userDetails) {

        UserResponse response =
                userService.getUserProfile(userDetails.getUsername());

        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateMyProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        UserResponse response =
                userService.updateProfile(userDetails.getUsername(), request);

        return ResponseEntity.ok(response);
    }
@PostMapping("/register/business-owner")
public ResponseEntity<String> registerBusinessOwner(
        @Valid @RequestBody RegisterRequest request) {

    String response = userService.registerBusinessOwner(request);

    return ResponseEntity.status(HttpStatus.CREATED).body(response);
}

}
