
package com.linex.dto;

import jakarta.validation.constraints.NotNull;

public class QueueJoinRequest {

    @NotNull(message = "Branch ID is required")
    private Long branchId;

    public Long getBranchId() {
        return branchId;
    }

    public void setBranchId(Long branchId) {
        this.branchId = branchId;
    }
}
