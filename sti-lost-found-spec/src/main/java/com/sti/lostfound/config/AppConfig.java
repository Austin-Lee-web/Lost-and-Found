package com.sti.lostfound.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Shared application settings. A @Bean method creates an object that Spring then gives
 * to any class that asks for it.
 */
@Configuration
public class AppConfig {

    /**
     * The password hasher. BCrypt turns "Admin123!" into a scrambled text that cannot be
     * reversed, so the database never stores a readable password.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
