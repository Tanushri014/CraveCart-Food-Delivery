package com.foodapp.orderservice.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http,
            @Value("${jwt.secret}") String secret) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/orders/restaurant/*", "/orders/*/restaurant-status")
                            .hasRole("RESTAURANT_OWNER")
                        .requestMatchers("/orders/assigned","/orders/available", "/orders/*/assign",
                                "/orders/*/delivery-status", "/orders/*/payment")
                        
                            .hasRole("DELIVERY_PARTNER")
                            .requestMatchers("/actuator/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/orders", "/orders/quote").hasRole("CUSTOMER")
                        .requestMatchers(HttpMethod.GET, "/orders/my", "/orders/*").hasRole("CUSTOMER")
                        .requestMatchers(HttpMethod.PATCH, "/orders/*/cancel").hasRole("CUSTOMER")
                        .anyRequest().denyAll())
                .exceptionHandling(e -> e.authenticationEntryPoint(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
                .addFilterBefore(new JwtFilter(secret),
                        UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}