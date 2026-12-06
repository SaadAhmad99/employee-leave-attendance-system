
package com.elams.employeeleaveattendance.service;

import com.elams.employeeleaveattendance.entity.*;
import com.elams.employeeleaveattendance.repository.*;
import com.elams.employeeleaveattendance.dto.LeaveBalanceDTO;

import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaveBalanceServiceTest {

    @Mock
    private LeaveBalanceRepository leaveBalanceRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private LeaveTypeRepository leaveTypeRepository;

    @InjectMocks
    private LeaveBalanceService leaveBalanceService;

    private Employee employee;
    private LeaveType leaveType;
    private LeaveBalance balance;

    @BeforeEach
    void setUp() {

        employee = new Employee();
        employee.setId(10L);
        employee.setActive(true);

        leaveType = new LeaveType();
        leaveType.setId(5L);
        leaveType.setActive(true);

        balance = new LeaveBalance();
        balance.setId(1L);
        balance.setYear(2026);
        balance.setAllocatedDays(new BigDecimal("20.0"));
        balance.setUsedDays(new BigDecimal("5.0"));
        balance.setEmployee(employee);
        balance.setLeaveType(leaveType);
    }

    @Test
    void createsBalanceAtValidLimits() {

        when(employeeRepository.findById(10L))
                .thenReturn(Optional.of(employee));

        when(leaveTypeRepository.findById(5L))
                .thenReturn(Optional.of(leaveType));

        when(leaveBalanceRepository.save(any(LeaveBalance.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LeaveBalance result = leaveBalanceService.createLeaveBalance(
                10L, 5L, 2000, new BigDecimal("9999.9"));

        assertEquals(2000, result.getYear());

        assertEquals(new BigDecimal("9999.9"),
                result.getAllocatedDays());

        assertEquals(BigDecimal.ZERO, result.getUsedDays());
    }

    @Test
    void rejectsInvalidYear() {

        assertEquals("Invalid leave year.",
                assertThrows(IllegalArgumentException.class,
                        () -> leaveBalanceService.createLeaveBalance(
                                10L, 5L, 1999, BigDecimal.TEN))
                        .getMessage());

        verifyNoInteractions(
                employeeRepository,
                leaveTypeRepository,
                leaveBalanceRepository);
    }

    @Test
    void rejectsNegativeOrMissingAllocation() {

        assertThrows(IllegalArgumentException.class,
                () -> leaveBalanceService.createLeaveBalance(
                        10L, 5L, 2026, new BigDecimal("-1")));

        assertThrows(IllegalArgumentException.class,
                () -> leaveBalanceService.createLeaveBalance(
                        10L, 5L, 2026, null));

        verifyNoInteractions(leaveBalanceRepository);
    }

    @Test
    void rejectsInvalidAllocationPrecision() {

        assertThrows(IllegalArgumentException.class,
                () -> leaveBalanceService.createLeaveBalance(
                        10L, 5L, 2026, new BigDecimal("10000")));

        assertThrows(IllegalArgumentException.class,
                () -> leaveBalanceService.createLeaveBalance(
                        10L, 5L, 2026, new BigDecimal("10.25")));

        verifyNoInteractions(leaveBalanceRepository);
    }

    @Test
    void rejectsDuplicateLeaveBalance() {

        when(employeeRepository.findById(10L))
                .thenReturn(Optional.of(employee));

        when(leaveTypeRepository.findById(5L))
                .thenReturn(Optional.of(leaveType));

        when(leaveBalanceRepository
                .findByEmployeeAndLeaveTypeAndYear(
                        employee, leaveType, 2026))
                .thenReturn(Optional.of(balance));

        assertThrows(IllegalArgumentException.class,
                () -> leaveBalanceService.createLeaveBalance(
                        10L, 5L, 2026, BigDecimal.TEN));

        verify(leaveBalanceRepository, never()).save(any());
    }

    @Test
    void updatesAllocatedDaysSuccessfully() {

        when(leaveBalanceRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(balance));

        when(leaveBalanceRepository.save(balance))
                .thenReturn(balance);

        LeaveBalance result = leaveBalanceService.updateAllocatedDays(
                1L, new BigDecimal("15.0"));

        assertEquals(new BigDecimal("15.0"),
                result.getAllocatedDays());

        assertEquals(new BigDecimal("10.0"),
                result.getRemainingDays());

        verify(leaveBalanceRepository).save(balance);
    }

    @Test
    void allowsAllocationEqualToUsedDays() {

        when(leaveBalanceRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(balance));

        when(leaveBalanceRepository.save(balance))
                .thenReturn(balance);

        LeaveBalance result = leaveBalanceService.updateAllocatedDays(
                1L, new BigDecimal("5.0"));

        assertEquals(0,
                result.getRemainingDays().compareTo(BigDecimal.ZERO));
    }

    @Test
    void rejectsAllocationBelowUsedDays() {

        when(leaveBalanceRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(balance));

        assertEquals(
                "Allocated days cannot be less than already used days.",
                assertThrows(IllegalArgumentException.class,
                        () -> leaveBalanceService.updateAllocatedDays(
                                1L, new BigDecimal("4.0")))
                        .getMessage());

        assertEquals(new BigDecimal("20.0"),
                balance.getAllocatedDays());

        verify(leaveBalanceRepository, never()).save(any());
    }

    @Test
    void rejectsInvalidStoredUsedDays() {

        balance.setUsedDays(null);

        when(leaveBalanceRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(balance));

        assertEquals(
                "Existing leave balance has invalid used days.",
                assertThrows(IllegalStateException.class,
                        () -> leaveBalanceService.updateAllocatedDays(
                                1L, BigDecimal.TEN))
                        .getMessage());

        verify(leaveBalanceRepository, never()).save(any());
    }

    @Test
    void dtoEnforcesLeaveBalanceLimits() {

        LeaveBalanceDTO dto = new LeaveBalanceDTO();

        dto.setEmployeeId(10L);
        dto.setLeaveTypeId(5L);
        dto.setYear(2000);
        dto.setAllocatedDays(new BigDecimal("9999.9"));

        try (ValidatorFactory factory =
                     Validation.buildDefaultValidatorFactory()) {

            var validator = factory.getValidator();

            assertTrue(validator.validate(dto).isEmpty());

            dto.setYear(1999);
            dto.setAllocatedDays(new BigDecimal("10000"));

            assertEquals(2, validator.validate(dto).size());

            dto.setYear(2026);
            dto.setAllocatedDays(new BigDecimal("10.25"));

            assertEquals(1, validator.validate(dto).size());
        }
    }
}
