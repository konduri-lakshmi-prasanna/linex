
package com.linex.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;

import com.linex.dto.BusinessRegistrationRequest;
import com.linex.dto.BusinessResponse;

import com.linex.entity.Business;
import com.linex.entity.BusinessStatus;
import com.linex.entity.Role;
import com.linex.entity.User;

import com.linex.exception.DuplicateResourceException;

import com.linex.repository.BusinessRepository;
import com.linex.repository.UserRepository;

@Service
public class BusinessService {

    private final BusinessRepository businessRepository;
    private final UserRepository userRepository;

    public BusinessService(
            BusinessRepository businessRepository,
            UserRepository userRepository) {

        this.businessRepository = businessRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public BusinessResponse registerBusiness(
            BusinessRegistrationRequest request,
            String ownerEmail) {

        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (owner.getRole() != Role.BUSINESS_OWNER) {
            throw new AccessDeniedException(
                    "Only business owners can register businesses");
        }

        if (businessRepository.existsByBusinessNameAndOwnerId(
                request.getBusinessName(), owner.getId())) {

            throw new DuplicateResourceException(
                    "You have already registered a business with this name");
        }

        Business business = new Business();

        business.setBusinessName(request.getBusinessName());
        business.setCategory(request.getCategory());
        business.setAddress(request.getAddress());
        business.setCity(request.getCity());
        business.setState(request.getState());
        business.setPincode(request.getPincode());
        business.setContactNumber(request.getContactNumber());

        business.setOwner(owner);
        business.setStatus(BusinessStatus.PENDING);

        Business savedBusiness = businessRepository.save(business);

        return new BusinessResponse(savedBusiness);
    }
}
