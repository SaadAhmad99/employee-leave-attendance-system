
package com.elams.employeeleaveattendance.service;

import com.elams.employeeleaveattendance.entity.Employee;
import com.elams.employeeleaveattendance.entity.PayrollSummary;
import com.elams.employeeleaveattendance.repository.EmployeeRepository;
import com.elams.employeeleaveattendance.repository.PayrollSummaryRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PayrollSummaryServiceTest {

    @Mock
    private PayrollSummaryRepository payrollRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private PayrollSummaryService payrollService;

    private Employee employee;

    @BeforeEach
    void setUp() {

        employee = new Employee();
        employee.setId(7L);
        employee.setActive(true);
    }

    @Test
    void calculatesNetSalaryWhenCreatingSummary() {

        when(employeeRepository.findById(7L))
                .thenReturn(Optional.of(employee));

        when(payrollRepository
                .findByEmployeeAndMonthAndYear(employee, 12, 2026))
                .thenReturn(Optional.empty());

        when(payrollRepository.save(any(PayrollSummary.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PayrollSummary result = payrollService.createPayrollSummary(
                7L, 12, 2026,
                new BigDecimal("50000.00"),
                new BigDecimal("5000.00"));

        assertEquals(new BigDecimal("45000.00"),
                result.getNetSalary());

        assertEquals(employee, result.getEmployee());

        verify(payrollRepository).save(any(PayrollSummary.class));
    }

    @Test
    void rejectsInvalidMonth() {

        assertThrows(IllegalArgumentException.class,
                () -> payrollService.createPayrollSummary(
                        7L, 13, 2026,
                        new BigDecimal("50000.00"),
                        BigDecimal.ZERO));

        verifyNoInteractions(employeeRepository, payrollRepository);
    }

    @Test
    void rejectsDeductionsGreaterThanGrossSalary() {

        assertThrows(IllegalArgumentException.class,
                () -> payrollService.createPayrollSummary(
                        7L, 12, 2026,
                        new BigDecimal("40000.00"),
                        new BigDecimal("45000.00")));

        verifyNoInteractions(employeeRepository, payrollRepository);
    }

    @Test
    void rejectsDuplicateMonthlySummary() {

        when(employeeRepository.findById(7L))
                .thenReturn(Optional.of(employee));

        when(payrollRepository
                .findByEmployeeAndMonthAndYear(employee, 12, 2026))
                .thenReturn(Optional.of(new PayrollSummary()));

        assertThrows(IllegalArgumentException.class,
                () -> payrollService.createPayrollSummary(
                        7L, 12, 2026,
                        new BigDecimal("50000.00"),
                        BigDecimal.ZERO));

        verify(payrollRepository, never()).save(any());
    }

    @Test
    void recalculatesNetSalaryWhenUpdatingSummary() {

        PayrollSummary summary = new PayrollSummary();

        summary.setId(1L);
        summary.setEmployee(employee);
        summary.setMonth(11);
        summary.setYear(2026);
        summary.setGrossSalary(new BigDecimal("50000.00"));
        summary.setDeductions(new BigDecimal("5000.00"));
        summary.setNetSalary(new BigDecimal("45000.00"));

        when(payrollRepository.findById(1L))
                .thenReturn(Optional.of(summary));

        when(payrollRepository
                .findByEmployeeAndMonthAndYear(employee, 12, 2026))
                .thenReturn(Optional.empty());

        when(payrollRepository.save(summary))
                .thenReturn(summary);

        PayrollSummary result = payrollService.updatePayrollSummary(
                1L, 12, 2026,
                new BigDecimal("60000.00"),
                new BigDecimal("7500.00"));

        assertEquals(new BigDecimal("52500.00"),
                result.getNetSalary());

        assertEquals(new BigDecimal("60000.00"),
                result.getGrossSalary());

        assertEquals(new BigDecimal("7500.00"),
                result.getDeductions());

        assertEquals(12, result.getMonth());
        assertEquals(2026, result.getYear());
        assertSame(employee, result.getEmployee());

        verify(payrollRepository).save(summary);
    }

    @Test
    void allowsZeroNetSalary() {

        when(employeeRepository.findById(7L))
                .thenReturn(Optional.of(employee));

        when(payrollRepository
                .findByEmployeeAndMonthAndYear(employee, 12, 2026))
                .thenReturn(Optional.empty());

        when(payrollRepository.save(any(PayrollSummary.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PayrollSummary result = payrollService.createPayrollSummary(
                7L, 12, 2026,
                new BigDecimal("50000.00"),
                new BigDecimal("50000.00"));

        assertEquals(new BigDecimal("0.00"),
                result.getNetSalary());

        verify(payrollRepository).save(any(PayrollSummary.class));
    }

    @Test
    void rejectsConflictingPayrollDuringUpdate() {

        PayrollSummary summary = new PayrollSummary();
        summary.setId(1L);
        summary.setEmployee(employee);

        PayrollSummary existing = new PayrollSummary();
        existing.setId(2L);
        existing.setEmployee(employee);

        when(payrollRepository.findById(1L))
                .thenReturn(Optional.of(summary));

        when(payrollRepository
                .findByEmployeeAndMonthAndYear(employee, 12, 2026))
                .thenReturn(Optional.of(existing));

        assertThrows(IllegalArgumentException.class,
                () -> payrollService.updatePayrollSummary(
                        1L, 12, 2026,
                        new BigDecimal("60000.00"),
                        new BigDecimal("5000.00")));

        verify(payrollRepository, never()).save(any());
    }

    @Test
    void rejectsInvalidSalaryPrecisionDuringUpdate() {

        assertThrows(IllegalArgumentException.class,
                () -> payrollService.updatePayrollSummary(
                        1L, 12, 2026,
                        new BigDecimal("50000.125"),
                        new BigDecimal("5000.00")));

        verifyNoInteractions(payrollRepository, employeeRepository);
    }
}
