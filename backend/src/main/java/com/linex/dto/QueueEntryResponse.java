
package com.linex.dto;

import java.time.LocalDateTime;

import com.linex.entity.QueueEntry;
import com.linex.entity.QueueStatus;

public class QueueEntryResponse {

    private Long id;
    private String tokenNumber;
    private QueueStatus status;
    private Long branchId;
    private String branchName;
    private Integer estimatedWaitMinutes;
    private LocalDateTime joinedAt;
    private LocalDateTime serviceStartedAt;

    public QueueEntryResponse(QueueEntry entry) {

        this.id = entry.getId();
        this.tokenNumber = entry.getTokenNumber();
        this.status = entry.getStatus();
        this.branchId = entry.getBranch().getId();
        this.branchName = entry.getBranch().getBranchName();
        this.estimatedWaitMinutes = entry.getEstimatedWaitMinutes();
        this.joinedAt = entry.getJoinedAt();
        this.serviceStartedAt = entry.getServiceStartedAt();
    }

    public Long getId() {
        return id;
    }

    public String getTokenNumber() {
        return tokenNumber;
    }

    public QueueStatus getStatus() {
        return status;
    }

    public Long getBranchId() {
        return branchId;
    }

    public String getBranchName() {
        return branchName;
    }

    public Integer getEstimatedWaitMinutes() {
        return estimatedWaitMinutes;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public LocalDateTime getServiceStartedAt() {
        return serviceStartedAt;
    }
}
