
package com.linex.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.linex.dto.QueueEntryResponse;
import com.linex.entity.QueueEntry;
import com.linex.repository.QueueEntryRepository;
import com.linex.repository.UserRepository;

@Service
public class QueueStatusService {

    private final QueueEntryRepository queueRepository;
    private final UserRepository userRepository;

    public QueueStatusService(
            QueueEntryRepository queueRepository,
            UserRepository userRepository) {
        this.queueRepository = queueRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public QueueEntryResponse getTokenStatus(
            Long queueEntryId, String customerEmail) {

        var customer = userRepository.findByEmail(customerEmail)
                .orElseThrow(() ->
                        new RuntimeException("Customer not found"));

        QueueEntry entry = queueRepository.findById(queueEntryId)
                .orElseThrow(() ->
                        new RuntimeException("Token not found"));

        if (!entry.getCustomer().getId().equals(customer.getId())) {
            throw new IllegalStateException(
                    "You cannot view another customer's token");
        }

        return new QueueEntryResponse(entry);
    }
}
