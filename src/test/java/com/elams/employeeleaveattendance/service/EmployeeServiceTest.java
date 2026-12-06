
package com.elams.employeeleaveattendance.service;

import com.elams.employeeleaveattendance.entity.Employee;
import com.elams.employeeleaveattendance.repository.EmployeeRepository;
import com.elams.employeeleaveattendance.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private EmployeeService employeeService;

    private Employee validEmployee() {
        Employee employee = new Employee();
        employee.setId(1L);
        employee.setEmployeeCode("EMP001");
        employee.setFullName("Test Employee");
        employee.setEmail("employee@example.com");
        employee.setDepartment("IT");
        employee.setJoiningDate(LocalDate.of(2026, 1, 1));
        employee.setMonthlySalary(new BigDecimal("50000"));
        employee.setActive(true);
        return employee;
    }

    @Test
    void addsValidEmployee() {
        Employee employee = validEmployee();

        when(employeeRepository.save(employee))
                .thenReturn(employee);

        Employee result = employeeService.addEmployee(employee);

        assertEquals("EMP001", result.getEmployeeCode());
        assertTrue(result.getActive());
        verify(employeeRepository).save(employee);
    }

    @Test
    void rejectsDuplicateEmployeeCode() {
        Employee employee = validEmployee();

        when(employeeRepository.findByEmployeeCode("EMP001"))
                .thenReturn(Optional.of(employee));

        assertEquals("Employee code already exists.",
                assertThrows(IllegalArgumentException.class,
                        () -> employeeService.addEmployee(employee))
                        .getMessage());

        verify(employeeRepository, never()).save(any());
    }

    @Test
    void rejectsDuplicateEmail() {
        Employee employee = validEmployee();

        when(employeeRepository.findByEmail("employee@example.com"))
                .thenReturn(Optional.of(employee));

        assertEquals("Email address already exists.",
                assertThrows(IllegalArgumentException.class,
                        () -> employeeService.addEmployee(employee))
                        .getMessage());

        verify(employeeRepository, never()).save(any());
    }

    @Test
    void allowsUpdateWithOwnCodeAndEmail() {
        Employee employee = validEmployee();
        Employee updated = validEmployee();
        updated.setFullName("Updated Employee");

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(employeeRepository.findByEmployeeCode("EMP001"))
                .thenReturn(Optional.of(employee));

        when(employeeRepository.findByEmail("employee@example.com"))
                .thenReturn(Optional.of(employee));

        when(employeeRepository.save(employee))
                .thenReturn(employee);

        Employee result = employeeService.updateEmployee(1L, updated);

        assertEquals("Updated Employee", result.getFullName());
    }

    @Test
    void rejectsUpdateWithAnotherEmployeeCode() {
        Employee employee = validEmployee();
        Employee another = validEmployee();
        another.setId(2L);

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(employeeRepository.findByEmployeeCode("EMP001"))
                .thenReturn(Optional.of(another));

        assertEquals("Employee code already exists.",
                assertThrows(IllegalArgumentException.class,
                        () -> employeeService.updateEmployee(1L, employee))
                        .getMessage());

        verify(employeeRepository, never()).save(any());
    }

    @Test
    void rejectsUpdateWithAnotherEmployeeEmail() {
        Employee employee = validEmployee();
        Employee another = validEmployee();
        another.setId(2L);

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(employeeRepository.findByEmail("employee@example.com"))
                .thenReturn(Optional.of(another));

        assertEquals("Email address already exists.",
                assertThrows(IllegalArgumentException.class,
                        () -> employeeService.updateEmployee(1L, employee))
                        .getMessage());

        verify(employeeRepository, never()).save(any());
    }

    @Test
    void rejectsBlankEmployeeCode() {
        Employee employee = validEmployee();
        employee.setEmployeeCode(" ");
        assertInvalid(employee, "Employee code is required.");
    }

    @Test
    void rejectsBlankEmployeeName() {
        Employee employee = validEmployee();
        employee.setFullName(" ");
        assertInvalid(employee, "Employee name is required.");
    }

    @Test
    void rejectsInvalidEmail() {
        Employee employee = validEmployee();
        employee.setEmail("invalid-email");
        assertInvalid(employee, "A valid email address is required.");
    }

    @Test
    void rejectsBlankDepartment() {
        Employee employee = validEmployee();
        employee.setDepartment(" ");
        assertInvalid(employee, "Department is required.");
    }

    @Test
    void rejectsMissingJoiningDate() {
        Employee employee = validEmployee();
        employee.setJoiningDate(null);
        assertInvalid(employee, "Joining date is required.");
    }

    @Test
    void rejectsNegativeSalary() {
        Employee employee = validEmployee();
        employee.setMonthlySalary(new BigDecimal("-1000"));
        assertInvalid(employee,
                "Monthly salary cannot be negative or empty.");
    }

    private void assertInvalid(Employee employee, String message) {
        assertEquals(message,
                assertThrows(IllegalArgumentException.class,
                        () -> employeeService.addEmployee(employee))
                        .getMessage());

        verifyNoInteractions(employeeRepository, userRepository);
    }
}

