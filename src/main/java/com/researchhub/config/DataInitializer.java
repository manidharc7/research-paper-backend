package com.researchhub.config;

import com.researchhub.entity.User;
import com.researchhub.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Create super admin if it doesn't exist
        createSuperAdminIfNotExists();
        System.out.println("DataInitializer: Super admin check completed.");
    }

    private void createSuperAdminIfNotExists() {
        String superAdminEmail = "manidharc@gmail.com";
        if (!userRepository.existsByEmail(superAdminEmail)) {
            User superAdmin = new User();
            superAdmin.setEmail(superAdminEmail);
            superAdmin.setPassword(passwordEncoder.encode("admin123")); // Default password
            superAdmin.setName("Super Admin");
            superAdmin.setRole(User.Role.ADMIN);
            superAdmin.setStatus(User.Status.ACTIVE);
            userRepository.save(superAdmin);
            System.out.println("Created super admin: " + superAdminEmail + " with password: admin123");
        } else {
            System.out.println("Super admin already exists: " + superAdminEmail);
        }
    }
}
