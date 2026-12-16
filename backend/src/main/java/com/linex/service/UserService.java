
package com.linex.service;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import com.linex.dto.RegisterRequest;
import com.linex.entity.User;
import com.linex.exception.DuplicateResourceException;
import com.linex.entity.Role;
import com.linex.repository.UserRepository;
import com.linex.dto.UserResponse;
import com.linex.dto.UpdateProfileRequest;
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public String registerUser(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already registered");
        }

        if (userRepository.existsByMobile(request.getMobile())) {
        	throw new DuplicateResourceException("Mobile number already registered");
        }

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setMobile(request.getMobile());

        user.setPassword(
            passwordEncoder.encode(request.getPassword())
        );

        user.setRole(Role.CUSTOMER);

        userRepository.save(user);

        return "Customer registered successfully!";
    }
    public UserResponse getUserProfile(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                    new RuntimeException("User not found"));

        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getMobile(),
                user.getRole().name(),
                user.getCreatedAt()
        );
    }
    @Transactional
    public UserResponse updateProfile(
            String email,
            UpdateProfileRequest request) {


    // Find the currently logged-in customer
    User user = userRepository.findByEmail(email)
            .orElseThrow(() ->
                new RuntimeException("User not found"));

    // Check whether another customer uses this mobile number
    if (userRepository.existsByMobileAndIdNot(
            request.getMobile(), user.getId())) {

        throw new DuplicateResourceException(
                "Mobile number already registered");
    }

    // Update permitted fields
    user.setName(request.getName());
    user.setMobile(request.getMobile());

    // Save updated customer details
    User updatedUser = userRepository.save(user);

    // Return safe response without password
    return new UserResponse(
            updatedUser.getId(),
            updatedUser.getName(),
            updatedUser.getEmail(),
            updatedUser.getMobile(),
            updatedUser.getRole().name(),
            updatedUser.getCreatedAt()
    );
}

public String registerBusinessOwner(RegisterRequest request) {

    if (userRepository.existsByEmail(request.getEmail())) {
        throw new DuplicateResourceException(
                "Email already registered");
    }

    if (userRepository.existsByMobile(request.getMobile())) {
        throw new DuplicateResourceException(
                "Mobile number already registered");
    }

    User user = new User();

    user.setName(request.getName());
    user.setEmail(request.getEmail());
    user.setMobile(request.getMobile());

    user.setPassword(
            passwordEncoder.encode(request.getPassword()));

    user.setRole(Role.BUSINESS_OWNER);

    userRepository.save(user);

    return "Business owner registered successfully!";
}


}
