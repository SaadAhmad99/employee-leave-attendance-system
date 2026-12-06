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
    @Mock private PayrollSummaryRepository payrollRepository;
    @Mock private EmployeeRepository employeeRepository;
    @InjectMocks private PayrollSummaryService payrollService;
    private Employee employee;

    @BeforeEach
    void setUp() {
        employee = new Employee();
        employee.setId(7L);
        employee.setActive(true);
    }

    @Test
    void calculatesNetSalaryWhenCreatingSummary() {
        when(employeeRepository.findById(7L)).thenReturn(Optional.of(employee));
        when(payrollRepository.findByEmployeeAndMonthAndYear(employee, 12, 2026)).thenReturn(Optional.empty());
        when(payrollRepository.save(any(PayrollSummary.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PayrollSummary result = payrollService.createPayrollSummary(7L, 12, 2026,
                new BigDecimal("50000.00"), new BigDecimal("5000.00"));

        assertEquals(new BigDecimal("45000.00"), result.getNetSalary());
        assertEquals(employee, result.getEmployee());
        verify(payrollRepository).save(any(PayrollSummary.class));
    }

    @Test
    void rejectsInvalidMonth() {
        assertThrows(IllegalArgumentException.class,
                () -> payrollService.createPayrollSummary(7L, 13, 2026,
                        new BigDecimal("50000.00"), BigDecimal.ZERO));
        verifyNoInteractions(employeeRepository, payrollRepository);
    }

    @Test
    void rejectsDeductionsGreaterThanGrossSalary() {
        assertThrows(IllegalArgumentException.class,
                () -> payrollService.createPayrollSummary(7L, 12, 2026,
                        new BigDecimal("40000.00"), new BigDecimal("45000.00")));
        verifyNoInteractions(employeeRepository, payrollRepository);
    }

    @Test
    void rejectsDuplicateMonthlySummary() {
        when(employeeRepository.findById(7L)).thenReturn(Optional.of(employee));
        when(payrollRepository.findByEmployeeAndMonthAndYear(employee, 12, 2026))
                .thenReturn(Optional.of(new PayrollSummary()));

        assertThrows(IllegalArgumentException.class,
                () -> payrollService.createPayrollSummary(7L, 12, 2026,
                        new BigDecimal("50000.00"), BigDecimal.ZERO));
        verify(payrollRepository, never()).save(any());
    }
}
