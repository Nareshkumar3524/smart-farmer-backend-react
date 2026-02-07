package com.smartfarmer.assistance.config;

import com.smartfarmer.assistance.domain.User;
import com.smartfarmer.assistance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Seeds sample data for testing when using dev profile.
 */
@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        User admin = User.builder()
                .name("Admin User")
                .mobile("9999999999")
                .password(passwordEncoder.encode("admin123"))
                .role(User.UserRole.ADMIN)
                .build();
        userRepository.save(admin);
        log.info("Created sample admin: mobile=9999999999, password=admin123");

        User farmer = User.builder()
                .name("Test Farmer")
                .mobile("9876543210")
                .password(passwordEncoder.encode("farmer123"))
                .role(User.UserRole.FARMER)
                .build();
        userRepository.save(farmer);
        log.info("Created sample farmer: mobile=9876543210, password=farmer123");

        User expert = User.builder()
                .name("Agriculture Expert")
                .mobile("8888888888")
                .password(passwordEncoder.encode("expert123"))
                .role(User.UserRole.EXPERT)
                .build();
        userRepository.save(expert);
        log.info("Created sample expert: mobile=8888888888, password=expert123");
    }
}
