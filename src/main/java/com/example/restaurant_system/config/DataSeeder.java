package com.example.restaurant_system.config;

import com.example.restaurant_system.user.entity.User;
import com.example.restaurant_system.user.repository.UserRepository;
import com.example.restaurant_system.user.role.Role;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.owner.username}")
    private String ownerUsername;

    @Value("${app.owner.email}")
    private String ownerEmail;

    @Value("${app.owner.password}")
    private String ownerPassword;

    @Override
    public void run(String... args) {
        if (userRepository.existsByUsername(ownerUsername)
                || userRepository.existsByEmail(ownerEmail)) {
            return;   // الـ Owner موجود، مفيش حاجة نعملها
        }

        User owner = new User();
        owner.setUsername(ownerUsername);
        owner.setEmail(ownerEmail);
        owner.setPassword(passwordEncoder.encode(ownerPassword));
        owner.getRoles().add(Role.RESTAURANT_OWNER);
        userRepository.save(owner);

        log.info("Owner account created: {}", ownerUsername);
    }
}