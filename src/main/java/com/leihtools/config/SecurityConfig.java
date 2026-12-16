package com.leihtools.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Sicherheitskonfiguration für LeihTools
 * <p>
 * Konfiguriert Spring Security für die Anwendung.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * PasswordEncoder Bean für Passwort-Verschlüsselung
     *
     * @return BCryptPasswordEncoder Instanz
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Security Filter Chain Konfiguration
     *
     * @param http HttpSecurity
     * @return SecurityFilterChain
     * @throws Exception bei Konfigurationsfehlern
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Für CLI und API deaktiviert
                .authorizeHttpRequests(authz -> authz
                        .requestMatchers("/api/users/register", "/api/users/login").permitAll()
                        .requestMatchers("/api/tools/**").permitAll() // Werkzeuge öffentlich sichtbar
                        .requestMatchers("/h2-console/**").permitAll() // H2 Console für Entwicklung
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                //.headers(headers -> headers.frameOptions().disable()) // Für H2 Console
                .httpBasic(httpBasic -> {
                }); // Basic Auth für CLI

        return http.build();
    }
}

