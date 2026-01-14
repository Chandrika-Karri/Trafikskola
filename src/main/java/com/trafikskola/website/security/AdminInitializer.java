package com.trafikskola.website.security;

import com.trafikskola.website.model.Role;
import com.trafikskola.website.model.User;
import com.trafikskola.website.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminInitializer {

    @Value("${ADMIN_EMAIL}")
    private String adminEmail;

    @Value("${ADMIN_PASSWORD}")
    private String adminPassword;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminInitializer(UserRepository userRepository,
                            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostConstruct
    public void createAdminIfNotExists() {
        if (userRepository.findByEmail(adminEmail).isEmpty()) {
            User superAdmin = new User();
            superAdmin.setEmail(adminEmail);
            superAdmin.setPassword(passwordEncoder.encode(adminPassword));
            superAdmin.setRole(Role.SUPER_ADMIN);
            superAdmin.setName("System Admin");

            userRepository.save(superAdmin);
            System.out.println("Super Admin created with email: " + adminEmail);
        }
    }
}
