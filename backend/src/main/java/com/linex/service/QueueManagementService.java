
package com.linex.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.linex.entity.*;
import com.linex.repository.BranchRepository;
import com.linex.repository.QueueEntryRepository;
import com.linex.repository.UserRepository;

@Service
public class QueueManagementService {

    private final QueueEntryRepository queueRepository;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;

    private static final int AVERAGE_SERVICE_MINUTES = 10;

    public QueueManagementService(
            QueueEntryRepository queueRepository,
            BranchRepository branchRepository,
            UserRepository userRepository) {

        this.queueRepository = queueRepository;
        this.branchRepository = branchRepository;
        this.userRepository = userRepository;
    }

    private Branch getOwnedBranch(Long branchId, String ownerEmail) {

        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() ->
                        new RuntimeException("Owner not found"));

        if (owner.getRole() != Role.BUSINESS_OWNER) {
            throw new IllegalStateException(
                    "Only business owners can manage this queue");
        }

        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() ->
                        new RuntimeException("Branch not found"));

        if (!branch.getBusiness().getOwner().getId()
                .equals(owner.getId())) {
            throw new IllegalStateException(
                    "You do not have access to this branch");
        }

        if (!branch.isActive()) {
            throw new IllegalStateException(
                    "This branch is inactive");
        }

        return branch;
    }

    @Transactional
    public QueueEntry callNext(Long branchId, String ownerEmail) {

        getOwnedBranch(branchId, ownerEmail);

        List<QueueEntry> waitingEntries =
                queueRepository
                        .findByBranchIdAndStatusOrderByJoinedAtAsc(
                                branchId, QueueStatus.WAITING);

        if (waitingEntries.isEmpty()) {
            throw new IllegalStateException(
                    "No customers are waiting");
        }

        QueueEntry nextCustomer = waitingEntries.get(0);

        nextCustomer.setStatus(QueueStatus.CALLED);
        nextCustomer.setCalledAt(LocalDateTime.now());

        queueRepository.save(nextCustomer);

        updateWaitingEstimates(branchId);

        return nextCustomer;
    }

    @Transactional
    public QueueEntry startService(
            Long branchId, Long queueEntryId, String ownerEmail) {

        getOwnedBranch(branchId, ownerEmail);

        QueueEntry entry = queueRepository
                .findByIdAndBranchId(queueEntryId, branchId)
                .orElseThrow(() ->
                        new RuntimeException("Queue entry not found"));

        if (entry.getStatus() != QueueStatus.CALLED) {
            throw new IllegalStateException(
                    "Only a called customer can start service");
        }

        entry.setStatus(QueueStatus.IN_SERVICE);
        entry.setServiceStartedAt(LocalDateTime.now());

        return queueRepository.save(entry);
    }

    @Transactional
    public QueueEntry completeService(
            Long branchId, Long queueEntryId, String ownerEmail) {

        getOwnedBranch(branchId, ownerEmail);

        QueueEntry entry = queueRepository
                .findByIdAndBranchId(queueEntryId, branchId)
                .orElseThrow(() ->
                        new RuntimeException("Queue entry not found"));

        if (entry.getStatus() != QueueStatus.IN_SERVICE) {
            throw new IllegalStateException(
                    "Service must be started before completion");
        }

        entry.setStatus(QueueStatus.COMPLETED);
        entry.setCompletedAt(LocalDateTime.now());

        QueueEntry savedEntry = queueRepository.save(entry);

        updateWaitingEstimates(branchId);

        return savedEntry;
    }

    private void updateWaitingEstimates(Long branchId) {

        List<QueueEntry> waitingEntries =
                queueRepository
                        .findByBranchIdAndStatusOrderByJoinedAtAsc(
                                branchId, QueueStatus.WAITING);

        int position = 1;

        for (QueueEntry entry : waitingEntries) {
            entry.setEstimatedWaitMinutes(
                    position * AVERAGE_SERVICE_MINUTES);
            position++;
        }

        queueRepository.saveAll(waitingEntries);
    }
}
