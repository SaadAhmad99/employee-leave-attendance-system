
package com.elams.employeeleaveattendance.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http)
                        throws Exception {

                http.authorizeHttpRequests(authorize -> authorize

                                // Public pages and static resources
                                .requestMatchers(
                                                "/login",
                                                "/error",
                                                "/css/**",
                                                "/js/**")
                                .permitAll()

                                // Employee self-service pages
                                .requestMatchers(
                                                "/attendance/my",
                                                "/leave-balances/my",
                                                "/leave-requests/my",
                                                "/leave-requests/new")
                                .hasRole("EMPLOYEE")

                                // Only employees can submit their own leave requests
                                .requestMatchers(
                                                HttpMethod.POST,
                                                "/leave-requests")
                                .hasRole("EMPLOYEE")

                                // HR/Admin management pages
                                .requestMatchers(
                                                "/employees/**",
                                                "/payroll/**",
                                                "/hr/reports/**",
                                                "/attendance/**",
                                                "/leave-balances/**",
                                                "/leave-requests",
                                                "/leave-requests/**",
                                                "/leave-types/**")
                                .hasRole("HR_ADMIN")

                                // All other pages require authentication
                                .anyRequest().authenticated());

                http.formLogin(form -> form
                                .loginPage("/login")
                                .defaultSuccessUrl("/dashboard", true)
                                .permitAll());

                http.logout(logout -> logout
                                .logoutSuccessUrl("/login?logout")
                                .permitAll());

                return http.build();
        }

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }
}
