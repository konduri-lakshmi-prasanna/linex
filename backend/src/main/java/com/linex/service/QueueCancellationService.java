
package com.linex.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.linex.entity.*;
import com.linex.repository.QueueEntryRepository;
import com.linex.repository.UserRepository;

@Service
public class QueueCancellationService {

    private final QueueEntryRepository queueRepository;
    private final UserRepository userRepository;

    public QueueCancellationService(
            QueueEntryRepository queueRepository,
            UserRepository userRepository) {
        this.queueRepository = queueRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public QueueEntry cancelQueue(
            Long queueEntryId, String customerEmail) {

        User customer = userRepository.findByEmail(customerEmail)
                .orElseThrow(() ->
                        new RuntimeException("Customer not found"));

        QueueEntry entry = queueRepository.findById(queueEntryId)
                .orElseThrow(() ->
                        new RuntimeException("Token not found"));

        if (!entry.getCustomer().getId().equals(customer.getId())) {
            throw new IllegalStateException(
                    "You cannot cancel another customer's token");
        }

        if (entry.getStatus() != QueueStatus.WAITING) {
            throw new IllegalStateException(
                    "Only waiting tokens can be cancelled");
        }

        entry.setStatus(QueueStatus.CANCELLED);

        QueueEntry savedEntry = queueRepository.save(entry);

        updateWaitingEstimates(entry.getBranch().getId());

        return savedEntry;
    }

    private void updateWaitingEstimates(Long branchId) {

        List<QueueEntry> waitingEntries =
                queueRepository
                        .findByBranchIdAndStatusOrderByJoinedAtAsc(
                                branchId, QueueStatus.WAITING);

        int position = 1;

        for (QueueEntry entry : waitingEntries) {
            entry.setEstimatedWaitMinutes(position * 10);
            position++;
        }

        queueRepository.saveAll(waitingEntries);
    }
}
