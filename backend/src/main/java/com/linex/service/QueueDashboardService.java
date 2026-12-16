
package com.linex.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.linex.dto.QueueManagementResponse;
import com.linex.entity.*;
import com.linex.repository.BranchRepository;
import com.linex.repository.QueueEntryRepository;
import com.linex.repository.UserRepository;

@Service
public class QueueDashboardService {

    private final BranchRepository branchRepository;
    private final QueueEntryRepository queueRepository;
    private final UserRepository userRepository;

    public QueueDashboardService(
            BranchRepository branchRepository,
            QueueEntryRepository queueRepository,
            UserRepository userRepository) {

        this.branchRepository = branchRepository;
        this.queueRepository = queueRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<QueueManagementResponse> getWaitingQueue(
            Long branchId, String ownerEmail) {

        User owner = validateOwnerAndBranch(branchId, ownerEmail);

        return queueRepository
                .findByBranchIdAndStatusOrderByJoinedAtAsc(
                        branchId, QueueStatus.WAITING)
                .stream()
                .map(QueueManagementResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<QueueManagementResponse> getActiveQueue(
            Long branchId, String ownerEmail) {

        User owner = validateOwnerAndBranch(branchId, ownerEmail);

        List<QueueStatus> activeStatuses = List.of(
                QueueStatus.WAITING,
                QueueStatus.CALLED,
                QueueStatus.IN_SERVICE
        );

        return queueRepository
                .findByBranchIdAndStatusInOrderByJoinedAtAsc(
                        branchId, activeStatuses)
                .stream()
                .map(QueueManagementResponse::new)
                .toList();
    }

    private User validateOwnerAndBranch(
            Long branchId, String ownerEmail) {

        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() ->
                        new RuntimeException("Owner not found"));

        if (owner.getRole() != Role.BUSINESS_OWNER) {
            throw new IllegalStateException(
                    "Only business owners can view this queue");
        }

        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() ->
                        new RuntimeException("Branch not found"));

        if (!branch.getBusiness().getOwner().getId()
                .equals(owner.getId())) {

            throw new IllegalStateException(
                    "You do not have access to this branch");
        }

        return owner;
    }
}
