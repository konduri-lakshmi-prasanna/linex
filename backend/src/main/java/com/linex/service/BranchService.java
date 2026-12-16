
package com.linex.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.linex.dto.BranchRegistrationRequest;
import com.linex.dto.BranchResponse;
import com.linex.entity.Branch;
import com.linex.entity.Business;
import com.linex.entity.BusinessStatus;
import com.linex.repository.BranchRepository;
import com.linex.repository.BusinessRepository;
import com.linex.repository.UserRepository;

@Service
public class BranchService {

    private final BranchRepository branchRepository;
    private final BusinessRepository businessRepository;
    private final UserRepository userRepository;

    public BranchService(
            BranchRepository branchRepository,
            BusinessRepository businessRepository,
            UserRepository userRepository) {

        this.branchRepository = branchRepository;
        this.businessRepository = businessRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public BranchResponse createBranch(
            Long businessId,
            String ownerEmail,
            BranchRegistrationRequest request) {

        var owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() ->
                        new RuntimeException("Owner not found"));

        Business business = businessRepository
                .findByIdAndOwnerId(businessId, owner.getId())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Business not found or access denied"));

        if (business.getStatus() != BusinessStatus.APPROVED) {
            throw new IllegalStateException(
                    "Business must be approved before adding branches");
        }

        if (branchRepository.existsByBranchNameAndBusinessId(
                request.getBranchName(), businessId)) {
            throw new IllegalArgumentException(
                    "Branch with this name already exists");
        }

        Branch branch = new Branch();

        branch.setBranchName(request.getBranchName());
        branch.setAddress(request.getAddress());
        branch.setCity(request.getCity());
        branch.setState(request.getState());
        branch.setPincode(request.getPincode());
        branch.setContactNumber(request.getContactNumber());
        branch.setLatitude(request.getLatitude());
        branch.setLongitude(request.getLongitude());
        branch.setBusiness(business);

        // Every newly created branch is active.
        branch.setActive(true);

        Branch savedBranch = branchRepository.save(branch);

        return new BranchResponse(savedBranch);
    }

    @Transactional(readOnly = true)
    public List<BranchResponse> getBranches(
            Long businessId,
            String ownerEmail) {

        var owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() ->
                        new RuntimeException("Owner not found"));

        Business business = businessRepository
                .findByIdAndOwnerId(businessId, owner.getId())
                .orElseThrow(() ->
                        new RuntimeException(
                                "Business not found or access denied"));

        return branchRepository.findByBusinessIdAndActiveTrue(businessId)
                .stream()
                .map(BranchResponse::new)
                .toList();
    }
}
