
package com.elams.employeeleaveattendance.config;

import com.elams.employeeleaveattendance.entity.Role;
import com.elams.employeeleaveattendance.entity.User;
import com.elams.employeeleaveattendance.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminAccountInitializer {

    @Value("${app.admin.username}")
    private String adminUsername;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Bean
    public CommandLineRunner createAdminAccount(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            if (userRepository.existsByUsername(adminUsername)) {
                System.out.println("HR/Admin account already exists.");
                return;
            }

            User admin = new User();

            admin.setUsername(adminUsername);
            admin.setPasswordHash(
                    passwordEncoder.encode(adminPassword)
            );
            admin.setRole(Role.HR_ADMIN);
            admin.setEnabled(true);

            userRepository.save(admin);

            System.out.println("Initial HR/Admin account created.");
        };
    }
}
