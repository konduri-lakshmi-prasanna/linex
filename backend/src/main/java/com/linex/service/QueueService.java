
package com.linex.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.linex.dto.QueueEntryResponse;
import com.linex.entity.*;
import com.linex.repository.BranchRepository;
import com.linex.repository.QueueEntryRepository;
import com.linex.repository.UserRepository;

@Service
public class QueueService {

    private static final int AVERAGE_SERVICE_MINUTES = 10;

    private final QueueEntryRepository queueRepository;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;

    public QueueService(
            QueueEntryRepository queueRepository,
            BranchRepository branchRepository,
            UserRepository userRepository) {

        this.queueRepository = queueRepository;
        this.branchRepository = branchRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public QueueEntryResponse joinQueue(
            Long branchId, String customerEmail) {

        User customer = userRepository.findByEmail(customerEmail)
                .orElseThrow(() ->
                        new RuntimeException("Customer not found"));

        if (customer.getRole() != Role.CUSTOMER) {
            throw new IllegalStateException(
                    "Only customers can join a queue");
        }

        Branch branch = branchRepository.findById(branchId)
                .orElseThrow(() ->
                        new RuntimeException("Branch not found"));

        if (!branch.isActive()) {
            throw new IllegalStateException(
                    "This branch is currently inactive");
        }

        if (branch.getBusiness().getStatus()
                != BusinessStatus.APPROVED) {
            throw new IllegalStateException(
                    "This business is not approved");
        }

        List<QueueStatus> activeStatuses = List.of(
                QueueStatus.WAITING,
                QueueStatus.CALLED,
                QueueStatus.IN_SERVICE
        );

        boolean alreadyJoined =
                queueRepository
                        .existsByCustomerIdAndBranchIdAndStatusIn(
                                customer.getId(),
                                branchId,
                                activeStatuses
                        );

        if (alreadyJoined) {
            throw new IllegalStateException(
                    "You already have an active token at this branch");
        }

        long waitingCustomers =
                queueRepository.countByBranchIdAndStatus(
                        branchId, QueueStatus.WAITING);

        int estimatedWait = Math.toIntExact(
                waitingCustomers * AVERAGE_SERVICE_MINUTES);

        QueueEntry entry = new QueueEntry();

        entry.setCustomer(customer);
        entry.setBranch(branch);
        entry.setStatus(QueueStatus.WAITING);
        entry.setEstimatedWaitMinutes(estimatedWait);

        // Save first to generate the database ID.
        entry.setTokenNumber("PENDING");
        entry = queueRepository.save(entry);

        // Use the generated ID to create a unique token.
        entry.setTokenNumber(
                "T" + String.format("%04d", entry.getId()));

        entry = queueRepository.save(entry);

        return new QueueEntryResponse(entry);
    }

    @Transactional(readOnly = true)
    public List<QueueEntryResponse> getMyQueue(String customerEmail) {

        User customer = userRepository.findByEmail(customerEmail)
                .orElseThrow(() ->
                        new RuntimeException("Customer not found"));

        return queueRepository
                .findByCustomerIdOrderByJoinedAtDesc(customer.getId())
                .stream()
                .map(QueueEntryResponse::new)
                .toList();
    }
}
