
package com.linex.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.linex.entity.Role;
import com.linex.entity.User;
import com.linex.repository.UserRepository;

@Component
public class SuperAdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${LINEX_ADMIN_NAME:}")
    private String adminName;

    @Value("${LINEX_ADMIN_EMAIL:}")
    private String adminEmail;

    @Value("${LINEX_ADMIN_PASSWORD:}")
    private String adminPassword;

    @Value("${LINEX_ADMIN_MOBILE:}")
    private String adminMobile;

    public SuperAdminInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        // Do not create an admin if credentials are missing
        if (adminName.isBlank()
                || adminEmail.isBlank()
                || adminPassword.isBlank()
                || adminMobile.isBlank()) {

            System.out.println(
                    "Super Admin initialization skipped: credentials not configured.");
            return;
        }

        // Never overwrite an existing account
        if (userRepository.existsByEmail(adminEmail)) {
            System.out.println("Super Admin email already exists.");
            return;
        }

        if (userRepository.existsByMobile(adminMobile)) {
            System.out.println("Super Admin mobile number already exists.");
            return;
        }

        User admin = new User();

        admin.setName(adminName);
        admin.setEmail(adminEmail);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setMobile(adminMobile);
        admin.setRole(Role.SUPER_ADMIN);

        userRepository.save(admin);

        System.out.println("Super Admin account created successfully.");
    }
}
