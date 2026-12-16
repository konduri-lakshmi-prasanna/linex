
package com.linex.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.linex.dto.QueueEntryResponse;
import com.linex.service.QueueStatusService;

@RestController
@RequestMapping("/api/queues")
@PreAuthorize("hasRole('CUSTOMER')")
public class QueueStatusController {

    private final QueueStatusService statusService;

    public QueueStatusController(QueueStatusService statusService) {
        this.statusService = statusService;
    }

    @GetMapping("/{queueEntryId}/status")
    public ResponseEntity<QueueEntryResponse> getTokenStatus(
            @PathVariable Long queueEntryId,
            @AuthenticationPrincipal UserDetails userDetails) {

        QueueEntryResponse response = statusService.getTokenStatus(
                queueEntryId,
                userDetails.getUsername());

        return ResponseEntity.ok(response);
    }
}
