package com.restauranttablereservationapi.restaurantmanagementsystem.config.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

// Kept out of SecurityConfig on purpose: SecurityConfig -> TokenHandler ->
// UserServiceImpl -> PasswordEncoder would otherwise close a bean cycle.
@Configuration
public class PasswordEncoderConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
