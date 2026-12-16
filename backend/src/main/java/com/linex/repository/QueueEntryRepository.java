
package com.linex.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.linex.entity.QueueEntry;
import com.linex.entity.QueueStatus;

@Repository
public interface QueueEntryRepository
        extends JpaRepository<QueueEntry, Long> {

    List<QueueEntry> findByBranchIdAndStatusOrderByJoinedAtAsc(
            Long branchId,
            QueueStatus status);

    List<QueueEntry> findByBranchIdAndStatusInOrderByJoinedAtAsc(
            Long branchId,
            List<QueueStatus> statuses);

    List<QueueEntry> findByCustomerIdOrderByJoinedAtDesc(
            Long customerId);

    Optional<QueueEntry> findByIdAndBranchId(
            Long id, Long branchId);

    boolean existsByCustomerIdAndBranchIdAndStatusIn(
            Long customerId,
            Long branchId,
            List<QueueStatus> statuses);

    long countByBranchIdAndStatus(
            Long branchId, QueueStatus status);

    long countByBranchIdAndStatusAndJoinedAtBefore(
            Long branchId,
            QueueStatus status,
            java.time.LocalDateTime joinedAt);

    @Query("""
            SELECT DISTINCT q.branch.id
            FROM QueueEntry q
            WHERE q.status IN :statuses
            """)
    List<Long> findDistinctBranchIdsByStatuses(
            @Param("statuses") List<QueueStatus> statuses);
}
