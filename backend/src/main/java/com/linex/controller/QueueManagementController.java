
package com.linex.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.linex.dto.QueueManagementResponse;
import com.linex.entity.QueueEntry;
import com.linex.service.QueueManagementService;

@RestController
@RequestMapping("/api/businesses/{branchId}/queue")
@PreAuthorize("hasRole('BUSINESS_OWNER')")
public class QueueManagementController {

    private final QueueManagementService queueService;

    public QueueManagementController(
            QueueManagementService queueService) {
        this.queueService = queueService;
    }

    @PostMapping("/call-next")
    public ResponseEntity<QueueManagementResponse> callNext(
            @PathVariable Long branchId,
            @AuthenticationPrincipal UserDetails userDetails) {

        QueueEntry entry = queueService.callNext(
                branchId, userDetails.getUsername());

        return ResponseEntity.ok(
                new QueueManagementResponse(entry));
    }

    @PatchMapping("/{queueEntryId}/start")
    public ResponseEntity<QueueManagementResponse> startService(
            @PathVariable Long branchId,
            @PathVariable Long queueEntryId,
            @AuthenticationPrincipal UserDetails userDetails) {

        QueueEntry entry = queueService.startService(
                branchId,
                queueEntryId,
                userDetails.getUsername());

        return ResponseEntity.ok(
                new QueueManagementResponse(entry));
    }

    @PatchMapping("/{queueEntryId}/complete")
    public ResponseEntity<QueueManagementResponse> completeService(
            @PathVariable Long branchId,
            @PathVariable Long queueEntryId,
            @AuthenticationPrincipal UserDetails userDetails) {

        QueueEntry entry = queueService.completeService(
                branchId,
                queueEntryId,
                userDetails.getUsername());

        return ResponseEntity.ok(
                new QueueManagementResponse(entry));
    }
}
