package com.mindbridge.mindbridge;

import com.mindbridge.mindbridge.model.*;
import com.mindbridge.mindbridge.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
@RequiredArgsConstructor
public class MindbridgeApplication {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public static void main(String[] args) {
        SpringApplication.run(MindbridgeApplication.class, args);
    }

    @Bean
    public CommandLineRunner initAdmin() {
        return args -> {
            // Créer Admin seulement s'il n'existe pas
            if (!userRepository.existsByEmail("admin@mindbridge.com")) {
                User admin = User.builder()
                        .email("admin@mindbridge.com")
                        .passwordHash(passwordEncoder.encode("Admin@1234"))
                        .role(RoleEnum.ADMIN)
                        .build();
                userRepository.save(admin);
                System.out.println("✅ Admin créé — email: admin@mindbridge.com / password: Admin@1234");
            } else {
                System.out.println("✅ Admin déjà existant");
            }
        };
    }
}
