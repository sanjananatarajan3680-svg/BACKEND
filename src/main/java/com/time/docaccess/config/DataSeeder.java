
package com.time.docaccess.config;

import com.time.docaccess.model.Role;
import com.time.docaccess.model.User;
import com.time.docaccess.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log =
            LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminName;
    private final String adminEmail;
    private final String adminPassword;

    public DataSeeder(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.name}") String adminName,
            @Value("${app.admin.email}") String adminEmail,
            @Value("${app.admin.password}") String adminPassword) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminName = adminName;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {

        if (adminEmail == null || adminEmail.isBlank()
                || adminPassword == null || adminPassword.isBlank()) {
            log.warn("Admin environment variables are missing.");
            return;
        }

        String email = adminEmail.trim().toLowerCase();

        User admin = userRepository.findByEmail(email).orElse(null);

        if (admin == null) {
            admin = User.builder()
                    .name(adminName)
                    .email(email)
                    .passwordHash(passwordEncoder.encode(adminPassword))
                    .role(Role.ADMIN)
                    .createdAt(Instant.now())
                    .build();

            userRepository.save(admin);
            log.info("Admin account created.");
            return;
        }

        if (admin.getRole() != Role.ADMIN) {
            log.error("Existing account is not an ADMIN. No changes made.");
            return;
        }

        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        userRepository.save(admin);

        log.info("Existing admin password updated successfully.");
    }
}
