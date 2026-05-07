package com.mall.init;

import com.mall.entity.User;
import com.mall.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Initialize default users if no users exist
        if (userRepository.count() == 0) {
            log.info("Initializing default users...");
            
            // Create admin user
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setEmail("admin@mall.com");
            admin.setPhone("13800000001");
            admin.setRole("ADMIN");
            userRepository.save(admin);
            log.info("Created admin user: admin / admin123");
            
            // Create regular user
            User user = new User();
            user.setUsername("user");
            user.setPassword(passwordEncoder.encode("user123"));
            user.setEmail("user@mall.com");
            user.setPhone("13800000002");
            user.setRole("USER");
            userRepository.save(user);
            log.info("Created regular user: user / user123");
            
            log.info("Default users initialized successfully!");
        } else {
            log.info("Users already exist, skipping initialization.");
        }
    }
}
