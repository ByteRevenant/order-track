package com.ordertrack.config;

import com.ordertrack.module1_auth.JwtAuthFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * MODULE 1 — Auth & User Management (Member 1)
 *
 * Endpoint-level role rules live here. If you add a new endpoint in
 * your own module that should be role-restricted, add the matcher
 * below rather than trying to enforce it only with @PreAuthorize —
 * having both the filter chain rule AND @PreAuthorize is the safer
 * pattern (defense in depth), but the filter chain is the one that
 * actually blocks unauthenticated requests before they reach your code.
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Module 1 — public
                .requestMatchers("/api/auth/**").permitAll()

                // Module 2 — public browse, restricted management
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/restaurants/**").permitAll()
                .requestMatchers("/api/restaurants/**").hasAnyRole("RESTAURANT", "ADMIN")

                // Module 3 — any authenticated user; fine-grained checks
                // (e.g. "is this customer's own order") happen in OrderService.
                .requestMatchers("/api/orders/**").authenticated()

                // Module 4 — delivery agents only
                .requestMatchers("/api/delivery/**").hasRole("AGENT")

                // Admin-only analytics (absorbed from the old standalone Admin module)
                .requestMatchers("/api/admin/**").hasRole("ADMIN")

                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
