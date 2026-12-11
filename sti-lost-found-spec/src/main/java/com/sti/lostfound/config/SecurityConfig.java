package com.sti.lostfound.config;

import com.sti.lostfound.security.CustomUserDetails;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

/**
 * WHAT THIS FILE DOES:
 * Sets the security rules: which URLs are public, which URLs only students or only admins may open,
 * the login and logout pages, and the access-denied page. After login, each user is sent to the
 * dashboard that their own class reports.
 *
 * DITO PUMAPASOK: OOP - polymorphism (Student and Admin each return a different dashboard URL through
 * getDashboardUrl()), and abstraction (the security filter chain is built from the HttpSecurity
 * interface). DSA - none in this file.
 */

/**
 * Who may open which page.
 * Students can open /student/**, admins can open /admin/**, and everyone else must log in first.
 * After login, each user goes to the dashboard that their own class reports (polymorphism).
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Builds the security rules.
     * CSRF protection stays on: Thymeleaf forms add the hidden token automatically.
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                        .requestMatchers("/login", "/access-denied", "/error", "/css/**", "/uploads/**").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/student/report").hasAnyRole("STUDENT", "ADMIN")   // admins can report lost or found items too
                        .requestMatchers("/student/**").hasRole("STUDENT")
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("username")
                        .successHandler(dashboardRedirect())
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll())
                .exceptionHandling(errors -> errors.accessDeniedPage("/access-denied"));
        return http.build();
    }

    /**
     * After a successful login, send the user to the page their own class says to open.
     * OOP: Polymorphism - Student and Admin each return a different dashboard URL.
     */
    private AuthenticationSuccessHandler dashboardRedirect() {
        return (request, response, authentication) -> {
            CustomUserDetails details = (CustomUserDetails) authentication.getPrincipal();
            response.sendRedirect(details.getUser().getDashboardUrl());
        };
    }
}
