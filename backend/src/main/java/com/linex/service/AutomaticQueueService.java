
package com.linex.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.linex.entity.QueueEntry;
import com.linex.entity.QueueStatus;
import com.linex.repository.QueueEntryRepository;

@Service
public class AutomaticQueueService {

    private static final int SERVICE_DURATION_MINUTES = 15;

    private final QueueEntryRepository queueRepository;

    public AutomaticQueueService(
            QueueEntryRepository queueRepository) {
        this.queueRepository = queueRepository;
    }

    // Runs automatically every second.
    @Scheduled(fixedDelay = 1000)
    @Transactional
    public void processQueues() {

        List<QueueStatus> activeStatuses = List.of(
                QueueStatus.WAITING,
                QueueStatus.CALLED,
                QueueStatus.IN_SERVICE
        );

        List<Long> branchIds =
                queueRepository.findDistinctBranchIdsByStatuses(
                        activeStatuses);

        for (Long branchId : branchIds) {
            processBranchQueue(branchId);
        }
    }

    private void processBranchQueue(Long branchId) {

        LocalDateTime now = LocalDateTime.now();

        // STEP 1: Check whether a customer is currently
        // receiving service.
        List<QueueEntry> servingCustomers =
                queueRepository
                        .findByBranchIdAndStatusOrderByJoinedAtAsc(
                                branchId,
                                QueueStatus.IN_SERVICE);

        if (!servingCustomers.isEmpty()) {

            boolean serviceStillRunning = false;

            for (QueueEntry customer : servingCustomers) {

                LocalDateTime startedAt =
                        customer.getServiceStartedAt();

                if (startedAt == null) {
                    customer.setServiceStartedAt(now);
                    serviceStillRunning = true;
                    continue;
                }

                long elapsedMinutes =
                        Duration.between(startedAt, now).toMinutes();

                if (elapsedMinutes >= SERVICE_DURATION_MINUTES) {

                    customer.setStatus(QueueStatus.COMPLETED);
                    customer.setCompletedAt(now);

                    queueRepository.save(customer);

                } else {
                    serviceStillRunning = true;
                }
            }

            // Do not call another customer while service
            // is still running, or in the same completion cycle.
            if (serviceStillRunning || !servingCustomers.isEmpty()) {
                return;
            }
        }

        // STEP 2: If a customer has already been called,
        // automatically start their service.
        List<QueueEntry> calledCustomers =
                queueRepository
                        .findByBranchIdAndStatusOrderByJoinedAtAsc(
                                branchId,
                                QueueStatus.CALLED);

        if (!calledCustomers.isEmpty()) {

            QueueEntry nextCustomer = calledCustomers.get(0);

            nextCustomer.setStatus(QueueStatus.IN_SERVICE);
            nextCustomer.setServiceStartedAt(now);

            queueRepository.save(nextCustomer);

            return;
        }

        // STEP 3: Nobody is being served.
        // Automatically call the first waiting customer.
        List<QueueEntry> waitingCustomers =
                queueRepository
                        .findByBranchIdAndStatusOrderByJoinedAtAsc(
                                branchId,
                                QueueStatus.WAITING);

        if (!waitingCustomers.isEmpty()) {

            QueueEntry nextCustomer = waitingCustomers.get(0);

            nextCustomer.setStatus(QueueStatus.CALLED);
            nextCustomer.setCalledAt(now);

            queueRepository.save(nextCustomer);
        }
    }
}
