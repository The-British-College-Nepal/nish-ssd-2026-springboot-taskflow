package com.ssd.taskflow.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Step 5: Spring Security 6 Configuration.
 *
 * NOTE FOR STEPS 1–4:
 * Right now this config permits all requests so you can focus on REST APIs, JPA, and Testing first.
 *
 * TODO (Step 5 — Authentication & Authorization):
 *  1. Add @EnableMethodSecurity on this class so @PreAuthorize("hasRole('ADMIN')") is enforced.
 *  2. Configure SecurityFilterChain:
 *     - Disable CSRF (stateless REST API)
 *     - Allow frames from sameOrigin (so /h2-console works)
 *     - Permit public access to: /api/health, /actuator/health, /swagger-ui/**, /swagger-ui.html, /v3/api-docs/**, /h2-console/**
 *     - Require authentication for all other endpoints (.anyRequest().authenticated())
 *     - Enable HTTP Basic (.httpBasic(Customizer.withDefaults()))
 *  3. Define a PasswordEncoder bean (BCryptPasswordEncoder).
 *  4. Define a UserDetailsService bean (InMemoryUserDetailsManager) with:
 *     - username: "alice", password: "password", roles: "USER"
 *     - username: "bob",   password: "password", roles: "USER"
 *     - username: "admin", password: "admin123", roles: "ADMIN", "USER"
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()
                );
        return http.build();
    }
}
