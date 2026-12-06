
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

            validateCredentials(username, password);

            String normalizedUsername = username.trim();

            Employee employee = getEligibleEmployee(employeeId);

            validateAccountAvailability(employeeId, normalizedUsername);

            User user = buildEmployeeAccount(
                    employee, normalizedUsername, password);

            return userRepository.save(user);
        }

        private void validateCredentials(String username, String password) {

            if (username == null || username.isBlank()) {
                throw new IllegalArgumentException(
                        "Username is required.");
            }

            if (password == null || password.length() < 8) {
                throw new IllegalArgumentException(
                        "Password must contain at least 8 characters.");
            }
        }

        private Employee getEligibleEmployee(Long employeeId) {

            Employee employee = employeeRepository.findById(employeeId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Employee not found."));

            if (!Boolean.TRUE.equals(employee.getActive())) {
                throw new IllegalArgumentException(
                        "Cannot create an account for an inactive employee.");
            }

            return employee;
        }

        private void validateAccountAvailability(
                Long employeeId, String username) {

            if (userRepository.findByEmployee_Id(employeeId).isPresent()) {
                throw new IllegalArgumentException(
                        "This employee already has a login account.");
            }

            if (userRepository.existsByUsername(username)) {
                throw new IllegalArgumentException(
                        "This username is already taken.");
            }
        }

        private User buildEmployeeAccount(
                Employee employee, String username, String password) {

            User user = new User();

            user.setUsername(username);
            user.setPasswordHash(passwordEncoder.encode(password));
            user.setRole(Role.EMPLOYEE);
            user.setEnabled(true);
            user.setEmployee(employee);

            return user;
        }

}
