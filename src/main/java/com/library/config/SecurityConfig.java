package com.library.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // Dev-friendly security: allow anonymous access to member registration and public GETs.
    http
        .csrf(csrf -> csrf.disable())
        .authorizeHttpRequests(auth -> auth
            // The application sets servlet context-path to '/api', so actual controller paths
            // are exposed as '/members'. Permit both with and without the '/api' prefix to be safe.
            .requestMatchers("/members", "/members/**", "/api/members", "/api/members/**").permitAll()
            .requestMatchers("/v3/api-docs/**", "/swagger-ui.html", "/swagger-ui/**", "/actuator/**").permitAll()
            .anyRequest().permitAll()
        )
        .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
