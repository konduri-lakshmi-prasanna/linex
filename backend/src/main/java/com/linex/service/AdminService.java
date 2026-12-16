
package com.linex.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.linex.dto.BusinessResponse;
import com.linex.entity.Business;
import com.linex.entity.BusinessStatus;
import com.linex.repository.BusinessRepository;

@Service
public class AdminService {

    private final BusinessRepository businessRepository;

    public AdminService(BusinessRepository businessRepository) {
        this.businessRepository = businessRepository;
    }

    // View all businesses waiting for approval
    @Transactional(readOnly = true)
    public List<BusinessResponse> getPendingBusinesses() {

        return businessRepository
                .findByStatusOrderByCreatedAtAsc(BusinessStatus.PENDING)
                .stream()
                .map(BusinessResponse::new)
                .toList();
    }

    // Approve a pending business
    @Transactional
    public BusinessResponse approveBusiness(Long businessId) {

        Business business = businessRepository.findById(businessId)
                .orElseThrow(() ->
                        new RuntimeException("Business not found"));

        if (business.getStatus() != BusinessStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending businesses can be approved");
        }

        business.setStatus(BusinessStatus.APPROVED);

        Business savedBusiness = businessRepository.save(business);

        return new BusinessResponse(savedBusiness);
    }

    // Reject a pending business
    @Transactional
    public BusinessResponse rejectBusiness(Long businessId) {

        Business business = businessRepository.findById(businessId)
                .orElseThrow(() ->
                        new RuntimeException("Business not found"));

        if (business.getStatus() != BusinessStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending businesses can be rejected");
        }

        business.setStatus(BusinessStatus.REJECTED);

        Business savedBusiness = businessRepository.save(business);

        return new BusinessResponse(savedBusiness);
    }

    // Suspend an approved business
    @Transactional
    public BusinessResponse suspendBusiness(Long businessId) {

        Business business = businessRepository.findById(businessId)
                .orElseThrow(() ->
                        new RuntimeException("Business not found"));

        if (business.getStatus() != BusinessStatus.APPROVED) {
            throw new IllegalStateException(
                    "Only approved businesses can be suspended");
        }

        business.setStatus(BusinessStatus.SUSPENDED);

        Business savedBusiness = businessRepository.save(business);

        return new BusinessResponse(savedBusiness);
    }
}
