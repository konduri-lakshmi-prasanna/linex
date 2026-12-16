
package com.linex.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.linex.dto.BusinessResponse;
import com.linex.dto.BranchResponse;
import com.linex.entity.Business;
import com.linex.entity.BusinessStatus;
import com.linex.repository.BusinessRepository;
import com.linex.repository.BranchRepository;

@Service
public class PublicBusinessService {

    private final BusinessRepository businessRepository;
    private final BranchRepository branchRepository;

    public PublicBusinessService(
            BusinessRepository businessRepository,
            BranchRepository branchRepository) {

        this.businessRepository = businessRepository;
        this.branchRepository = branchRepository;
    }

    @Transactional(readOnly = true)
    public List<BusinessResponse> getApprovedBusinesses() {

        return businessRepository
                .findByStatus(BusinessStatus.APPROVED)
                .stream()
                .map(BusinessResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BranchResponse> getBusinessBranches(Long businessId) {

        Business business = businessRepository.findById(businessId)
                .filter(b -> b.getStatus() == BusinessStatus.APPROVED)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Approved business not found"));

        return branchRepository
                .findByBusinessIdAndActiveTrue(business.getId())
                .stream()
                .map(BranchResponse::new)
                .toList();
    }
}
