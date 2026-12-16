package com.payroll.employee;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminInitializer
{
    private static final Logger logger =
            LoggerFactory.getLogger(AdminInitializer.class);

    @Bean
    public CommandLineRunner createInitialAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${ADMIN_PASSWORD:}") String adminPassword) {

        return args -> {
            if(userRepository.findByUsername("admin").isPresent())
            {
                logger.info("Admin account already exists.");
                return;
            }

            if(adminPassword.isBlank()){
                logger.warn(
                        "ADMIN_PASSWORD is not configured. Admin account was not created."
                );
                return;
            }

            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRole("ADMIN");

            userRepository.save(admin);

            logger.info("Initial admin account created successfully.");
        };
    }


}