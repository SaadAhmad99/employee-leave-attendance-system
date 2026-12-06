
package com.elams.employeeleaveattendance.service;

import com.elams.employeeleaveattendance.entity.Employee;
import com.elams.employeeleaveattendance.entity.Role;
import com.elams.employeeleaveattendance.entity.User;
import com.elams.employeeleaveattendance.repository.EmployeeRepository;
import com.elams.employeeleaveattendance.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserAccountService {

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    public UserAccountService(
            UserRepository userRepository,
            EmployeeRepository employeeRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User createEmployeeAccount(
            Long employeeId,
            String username,
            String password) {

        // Validate username
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException(
                    "Username is required.");
        }

        String normalizedUsername = username.trim();

        // Validate password
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters.");
        }

        // Find employee
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Employee not found."));

        // Do not create accounts for inactive employees
        if (!Boolean.TRUE.equals(employee.getActive())) {
            throw new IllegalArgumentException(
                    "Cannot create an account for an inactive employee.");
        }

        // Check whether employee already has an account
        if (userRepository.findByEmployee_Id(employeeId).isPresent()) {
            throw new IllegalArgumentException(
                    "This employee already has a login account.");
        }

        // Check username uniqueness after trimming
        if (userRepository.existsByUsername(normalizedUsername)) {
            throw new IllegalArgumentException(
                    "This username is already taken.");
        }

        // Create employee user account
        User user = new User();

        user.setUsername(normalizedUsername);
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRole(Role.EMPLOYEE);
        user.setEnabled(true);
        user.setEmployee(employee);

        return userRepository.save(user);
    }
}
