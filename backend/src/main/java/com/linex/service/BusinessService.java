
package com.linex.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.linex.dto.BusinessRegistrationRequest;
import com.linex.dto.BusinessResponse;

import com.linex.entity.Business;
import com.linex.entity.BusinessStatus;
import com.linex.entity.Branch;
import com.linex.entity.Role;
import com.linex.entity.User;

import com.linex.exception.DuplicateResourceException;

import com.linex.repository.BusinessRepository;
import com.linex.repository.BranchRepository;
import com.linex.repository.UserRepository;

@Service
public class BusinessService {

    private final BusinessRepository businessRepository;
    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public BusinessService(
            BusinessRepository businessRepository,
            BranchRepository branchRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.businessRepository = businessRepository;
        this.branchRepository = branchRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public BusinessResponse registerBusiness(
            BusinessRegistrationRequest request) {

        // Check whether the owner email already exists
        if (userRepository.existsByEmail(
                request.getOwnerEmail())) {

            throw new DuplicateResourceException(
                    "This email is already registered");
        }

        // Check whether the owner mobile already exists
        if (userRepository.existsByMobile(
                request.getOwnerMobile())) {

            throw new DuplicateResourceException(
                    "This mobile number is already registered");
        }

        // STEP 1: Create the first owner account
        User owner = new User();

        owner.setName(request.getOwnerName());
        owner.setEmail(request.getOwnerEmail());
        owner.setMobile(request.getOwnerMobile());

        owner.setPassword(
                passwordEncoder.encode(
                        request.getOwnerPassword()));

        owner.setRole(Role.BUSINESS_OWNER);

        User savedOwner = userRepository.save(owner);

        // STEP 2: Create the organisation
        Business business = new Business();

        business.setBusinessName(request.getBusinessName());
        business.setCategory(request.getCategory());
        business.setAddress(request.getAddress());
        business.setCity(request.getCity());
        business.setState(request.getState());
        business.setPincode(request.getPincode());
        business.setContactNumber(request.getContactNumber());

        business.setOwner(savedOwner);
        business.setStatus(BusinessStatus.PENDING);

        Business savedBusiness =
                businessRepository.save(business);

        // STEP 3: Automatically create the first branch
        Branch branch = new Branch();

        branch.setBranchName(request.getBranchName());
        branch.setAddress(request.getAddress());
        branch.setCity(request.getCity());
        branch.setState(request.getState());
        branch.setPincode(request.getPincode());
        branch.setContactNumber(request.getContactNumber());

        branch.setBusiness(savedBusiness);
        branch.setActive(true);

        branchRepository.save(branch);

        // Return the registered organisation
        return new BusinessResponse(savedBusiness);
    }
}
