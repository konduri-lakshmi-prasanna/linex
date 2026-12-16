
package com.linex.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.linex.dto.QueueManagementResponse;
import com.linex.entity.QueueEntry;
import com.linex.service.QueueCancellationService;

@RestController
@RequestMapping("/api/queues")
@PreAuthorize("hasRole('CUSTOMER')")
public class QueueCancellationController {

    private final QueueCancellationService cancellationService;

    public QueueCancellationController(
            QueueCancellationService cancellationService) {
        this.cancellationService = cancellationService;
    }

    @PatchMapping("/{queueEntryId}/cancel")
    public ResponseEntity<QueueManagementResponse> cancelQueue(
            @PathVariable Long queueEntryId,
            @AuthenticationPrincipal UserDetails userDetails) {

        QueueEntry entry = cancellationService.cancelQueue(
                queueEntryId,
                userDetails.getUsername());

        return ResponseEntity.ok(
                new QueueManagementResponse(entry));
    }
}
