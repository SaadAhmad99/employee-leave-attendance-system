
package com.elams.employeeleaveattendance.service;

import com.elams.employeeleaveattendance.entity.Employee;
import com.elams.employeeleaveattendance.entity.User;
import com.elams.employeeleaveattendance.repository.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Get the currently logged-in user
    public User getCurrentUser(Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()) {
            throw new IllegalArgumentException(
                    "User is not authenticated.");
        }

        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Logged-in user not found."));
    }

    // Get the employee linked to the logged-in account
    public Employee getCurrentEmployee(Authentication authentication) {

        User user = getCurrentUser(authentication);

        if (user.getEmployee() == null) {
            throw new IllegalArgumentException(
                    "No employee record is linked to this account.");
        }

        return user.getEmployee();
    }
}
