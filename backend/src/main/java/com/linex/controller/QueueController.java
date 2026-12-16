
package com.linex.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.linex.dto.QueueEntryResponse;
import com.linex.dto.QueueJoinRequest;
import com.linex.service.QueueService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/queues")
@PreAuthorize("hasRole('CUSTOMER')")
public class QueueController {

    private final QueueService queueService;

    public QueueController(QueueService queueService) {
        this.queueService = queueService;
    }

    @PostMapping("/join")
    public ResponseEntity<QueueEntryResponse> joinQueue(
            @Valid @RequestBody QueueJoinRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {

        QueueEntryResponse response = queueService.joinQueue(
                request.getBranchId(),
                userDetails.getUsername()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/my")
    public ResponseEntity<List<QueueEntryResponse>> getMyQueue(
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(
                queueService.getMyQueue(userDetails.getUsername())
        );
    }
}
