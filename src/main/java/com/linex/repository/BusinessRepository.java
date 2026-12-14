
package com.linex.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.linex.entity.Business;

@Repository
public interface BusinessRepository
        extends JpaRepository<Business, Long> {

    // Find all businesses registered by a particular owner
    List<Business> findByOwnerId(Long ownerId);

    // Find a particular business belonging to an owner
    Optional<Business> findByIdAndOwnerId(Long id, Long ownerId);

    // Check whether a business name already exists for an owner
    boolean existsByBusinessNameAndOwnerId(
            String businessName, Long ownerId);
}
