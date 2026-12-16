
package com.linex.dto;

import java.time.LocalDateTime;

import com.linex.entity.QueueEntry;
import com.linex.entity.QueueStatus;

public class QueueManagementResponse {

    private Long id;
    private String tokenNumber;
    private String customerName;
    private QueueStatus status;
    private Integer estimatedWaitMinutes;
    private LocalDateTime joinedAt;
    private LocalDateTime calledAt;
    private LocalDateTime serviceStartedAt;
    private LocalDateTime completedAt;

    public QueueManagementResponse(QueueEntry entry) {

        this.id = entry.getId();
        this.tokenNumber = entry.getTokenNumber();

        this.customerName = entry.getCustomer().getName();

        this.status = entry.getStatus();
        this.estimatedWaitMinutes = entry.getEstimatedWaitMinutes();
        this.joinedAt = entry.getJoinedAt();
        this.calledAt = entry.getCalledAt();
        this.serviceStartedAt = entry.getServiceStartedAt();
        this.completedAt = entry.getCompletedAt();
    }

    public Long getId() {
        return id;
    }

    public String getTokenNumber() {
        return tokenNumber;
    }

    public String getCustomerName() {
        return customerName;
    }

    public QueueStatus getStatus() {
        return status;
    }

    public Integer getEstimatedWaitMinutes() {
        return estimatedWaitMinutes;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public LocalDateTime getCalledAt() {
        return calledAt;
    }

    public LocalDateTime getServiceStartedAt() {
        return serviceStartedAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
}
