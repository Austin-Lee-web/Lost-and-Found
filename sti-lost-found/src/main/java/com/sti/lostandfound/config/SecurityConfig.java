package com.sti.lostandfound.config;

import com.sti.lostandfound.model.ActivityType;
import com.sti.lostandfound.security.CustomUserDetails;
import com.sti.lostandfound.service.ActivityLogService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * URL access rules. Students can only open /student/** and claim items.
 * Only administrators can open /admin/**. Every other page needs a sign-in.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   ActivityLogService activityLogService) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
  
    .requestMatchers("/login", "/error", "/css/**", "/js/**", "/h2-console/**").permitAll()
    .requestMatchers("/admin/**").hasRole("ADMIN")
    .requestMatchers("/student/**").hasRole("STUDENT")
    .requestMatchers("/items/*/claim").hasRole("STUDENT")
    .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("username")
                        .passwordParameter("password")
                        .successHandler((request, response, authentication) -> {
                            CustomUserDetails details = (CustomUserDetails) authentication.getPrincipal();
                            activityLogService.log(ActivityType.LOGIN, "Signed in", details.getUser());
                            response.sendRedirect(request.getContextPath() + details.getUser().getDashboardPath());
                        })
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll())
                .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));
        return http.build();
    }
}
