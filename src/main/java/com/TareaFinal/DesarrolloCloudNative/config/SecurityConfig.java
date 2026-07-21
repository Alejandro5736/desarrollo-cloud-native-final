package com.TareaFinal.DesarrolloCloudNative.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable()) // Deshabilita CSRF para poder hacer POST sin tokens
            .authorizeHttpRequests(auth -> auth
                .anyRequest().permitAll() // Permite el acceso a todos los endpoints para agilizar la entrega
            );
        return http.build();
    }
}