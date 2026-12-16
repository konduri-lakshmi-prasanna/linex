
package com.linex.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.linex.entity.Branch;

@Repository
public interface BranchRepository extends JpaRepository<Branch, Long> {

    List<Branch> findByBusinessId(Long businessId);

    List<Branch> findByBusinessIdAndActiveTrue(Long businessId);

    Optional<Branch> findByIdAndBusinessId(Long branchId, Long businessId);

    boolean existsByBranchNameAndBusinessId(
            String branchName, Long businessId);
}
