package com.elams.employeeleaveattendance.service;

import com.elams.employeeleaveattendance.entity.Employee;
import com.elams.employeeleaveattendance.entity.Role;
import com.elams.employeeleaveattendance.entity.User;
import com.elams.employeeleaveattendance.repository.EmployeeRepository;
import com.elams.employeeleaveattendance.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserAccountServiceTest {
    @Mock private UserRepository userRepository;
    @Mock private EmployeeRepository employeeRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @InjectMocks private UserAccountService userAccountService;
    private Employee employee;

    @BeforeEach
    void setUp() {
        employee = new Employee();
        employee.setId(3L);
        employee.setActive(true);
    }

    @Test
    void createsEmployeeAccountWithTrimmedUsernameAndEncodedPassword() {
        when(employeeRepository.findById(3L)).thenReturn(Optional.of(employee));
        when(userRepository.findByEmployee_Id(3L)).thenReturn(Optional.empty());
        when(userRepository.existsByUsername("employee.one")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded-value");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User result = userAccountService.createEmployeeAccount(3L, " employee.one ", "password123");

        assertEquals("employee.one", result.getUsername());
        assertEquals("encoded-value", result.getPasswordHash());
        assertEquals(Role.EMPLOYEE, result.getRole());
        assertEquals(employee, result.getEmployee());
        verify(passwordEncoder).encode("password123");
    }

    @Test
    void rejectsPasswordShorterThanEightCharacters() {
        assertThrows(IllegalArgumentException.class,
                () -> userAccountService.createEmployeeAccount(3L, "employee.one", "short"));
        verifyNoInteractions(employeeRepository, userRepository, passwordEncoder);
    }

    @Test
    void rejectsDuplicateUsername() {
        when(employeeRepository.findById(3L)).thenReturn(Optional.of(employee));
        when(userRepository.findByEmployee_Id(3L)).thenReturn(Optional.empty());
        when(userRepository.existsByUsername("employee.one")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> userAccountService.createEmployeeAccount(3L, "employee.one", "password123"));
        verify(userRepository, never()).save(any());
    }

@Test
void rejectsBlankUsername() {
    assertThrows(IllegalArgumentException.class,
            () -> userAccountService.createEmployeeAccount(
                    3L, " ", "password123"));

    verifyNoInteractions(employeeRepository,
            userRepository, passwordEncoder);
}

@Test
void rejectsMissingEmployee() {
    when(employeeRepository.findById(3L))
            .thenReturn(Optional.empty());

    assertThrows(IllegalArgumentException.class,
            () -> userAccountService.createEmployeeAccount(
                    3L, "employee.one", "password123"));

    verifyNoInteractions(userRepository, passwordEncoder);
}

@Test
void rejectsInactiveEmployee() {
    employee.setActive(false);

    when(employeeRepository.findById(3L))
            .thenReturn(Optional.of(employee));

    assertThrows(IllegalArgumentException.class,
            () -> userAccountService.createEmployeeAccount(
                    3L, "employee.one", "password123"));

    verifyNoInteractions(userRepository, passwordEncoder);
}

@Test
void rejectsEmployeeWithExistingAccount() {
    when(employeeRepository.findById(3L))
            .thenReturn(Optional.of(employee));

    when(userRepository.findByEmployee_Id(3L))
            .thenReturn(Optional.of(new User()));

    assertThrows(IllegalArgumentException.class,
            () -> userAccountService.createEmployeeAccount(
                    3L, "employee.one", "password123"));

    verify(userRepository, never()).save(any(User.class));
    verifyNoInteractions(passwordEncoder);
}

}
