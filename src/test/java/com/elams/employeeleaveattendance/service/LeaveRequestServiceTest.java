
package com.elams.employeeleaveattendance.service;

import com.elams.employeeleaveattendance.dto.LeaveRequestData;
import com.elams.employeeleaveattendance.entity.*;
import com.elams.employeeleaveattendance.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaveRequestServiceTest {

    @Mock
    private LeaveRequestRepository leaveRequestRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private LeaveTypeRepository leaveTypeRepository;

    @Mock
    private LeaveBalanceRepository leaveBalanceRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private LeaveRequestService leaveRequestService;

    private Employee employee;
    private LeaveType leaveType;
    private LeaveBalance balance;

    @BeforeEach
    void setUp() {

        employee = new Employee();
        employee.setId(11L);
        employee.setActive(true);

        leaveType = new LeaveType();
        leaveType.setId(5L);
        leaveType.setActive(true);

        balance = new LeaveBalance();
        balance.setAllocatedDays(new BigDecimal("10.0"));
        balance.setUsedDays(new BigDecimal("2.0"));
        balance.setYear(2026);
    }

    @Test
    void submitsPendingRequestAndCountsWeekdaysOnly() {

        LocalDate monday = LocalDate.of(2026, 12, 7);
        LocalDate tuesday = LocalDate.of(2026, 12, 8);

        when(employeeRepository.findById(11L))
                .thenReturn(Optional.of(employee));

        when(leaveTypeRepository.findById(5L))
                .thenReturn(Optional.of(leaveType));

        when(leaveRequestRepository
                .existsByEmployeeAndStatusInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        eq(employee), any(), eq(tuesday), eq(monday)))
                .thenReturn(false);

        when(leaveBalanceRepository
                .findByEmployeeAndLeaveTypeAndYear(
                        employee, leaveType, 2026))
                .thenReturn(Optional.of(balance));

        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LeaveRequestData data = new LeaveRequestData(
                11L, 5L, monday, tuesday, "  Personal work  ");

        LeaveRequest result =
                leaveRequestService.submitLeaveRequest(data);

        assertEquals(LeaveStatus.PENDING, result.getStatus());
        assertEquals(new BigDecimal("2"), result.getTotalDays());
        assertEquals("Personal work", result.getReason());

        assertEquals(new BigDecimal("2.0"), balance.getUsedDays(),
                "Submitting a request must not deduct leave balance.");
    }

    @Test
    void rejectsDateRangeWhereEndPrecedesStart() {

        when(employeeRepository.findById(11L))
                .thenReturn(Optional.of(employee));

        when(leaveTypeRepository.findById(5L))
                .thenReturn(Optional.of(leaveType));

        LeaveRequestData data = new LeaveRequestData(
                11L,
                5L,
                LocalDate.of(2026, 12, 9),
                LocalDate.of(2026, 12, 8),
                "Reason");

        assertThrows(IllegalArgumentException.class,
                () -> leaveRequestService.submitLeaveRequest(data));

        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    void rejectsOverlappingPendingOrApprovedRequest() {

        LocalDate monday = LocalDate.of(2026, 12, 7);
        LocalDate tuesday = LocalDate.of(2026, 12, 8);

        when(employeeRepository.findById(11L))
                .thenReturn(Optional.of(employee));

        when(leaveTypeRepository.findById(5L))
                .thenReturn(Optional.of(leaveType));

        when(leaveRequestRepository
                .existsByEmployeeAndStatusInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        eq(employee), any(), eq(tuesday), eq(monday)))
                .thenReturn(true);

        LeaveRequestData data = new LeaveRequestData(
                11L, 5L, monday, tuesday, "Reason");

        assertThrows(IllegalArgumentException.class,
                () -> leaveRequestService.submitLeaveRequest(data));

        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    void approvalDeductsWorkingDaysFromBalance() {

        LocalDate monday = LocalDate.of(2026, 12, 7);
        LocalDate tuesday = LocalDate.of(2026, 12, 8);

        LeaveRequest request = new LeaveRequest();
        request.setEmployee(employee);
        request.setLeaveType(leaveType);
        request.setStartDate(monday);
        request.setEndDate(tuesday);
        request.setStatus(LeaveStatus.PENDING);

        User reviewer = new User();
        reviewer.setRole(Role.HR_ADMIN);
        reviewer.setEnabled(true);

        when(leaveRequestRepository.findByIdForUpdate(21L))
                .thenReturn(Optional.of(request));

        when(userRepository.findById(2L))
                .thenReturn(Optional.of(reviewer));

        when(leaveBalanceRepository
                .findByEmployeeAndLeaveTypeAndYearForUpdate(
                        employee, leaveType, 2026))
                .thenReturn(Optional.of(balance));

        when(leaveBalanceRepository.save(any(LeaveBalance.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LeaveRequest result =
                leaveRequestService.approveLeaveRequest(21L, 2L);

        assertEquals(LeaveStatus.APPROVED, result.getStatus());
        assertEquals(new BigDecimal("4.0"), balance.getUsedDays());
        assertSame(reviewer, result.getReviewedBy());

        verify(leaveBalanceRepository).save(balance);
    }

    @Test
    void rejectionDoesNotChangeLeaveBalance() {

        LeaveRequest request = new LeaveRequest();
        request.setStatus(LeaveStatus.PENDING);

        User reviewer = new User();
        reviewer.setRole(Role.HR_ADMIN);
        reviewer.setEnabled(true);

        when(leaveRequestRepository.findByIdForUpdate(22L))
                .thenReturn(Optional.of(request));

        when(userRepository.findById(2L))
                .thenReturn(Optional.of(reviewer));

        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LeaveRequest result =
                leaveRequestService.rejectLeaveRequest(22L, 2L);

        assertEquals(LeaveStatus.REJECTED, result.getStatus());

        verifyNoInteractions(leaveBalanceRepository);
    }

    @Test
    void rejectsSubmissionWhenLeaveBalanceIsInsufficient() {

        LocalDate monday = LocalDate.of(2026, 12, 7);

        when(employeeRepository.findById(11L))
                .thenReturn(Optional.of(employee));

        when(leaveTypeRepository.findById(5L))
                .thenReturn(Optional.of(leaveType));

        when(leaveRequestRepository
                .existsByEmployeeAndStatusInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        eq(employee), any(), eq(monday), eq(monday)))
                .thenReturn(false);

        balance.setAllocatedDays(new BigDecimal("1.0"));
        balance.setUsedDays(new BigDecimal("1.0"));

        when(leaveBalanceRepository
                .findByEmployeeAndLeaveTypeAndYear(
                        employee, leaveType, 2026))
                .thenReturn(Optional.of(balance));

        LeaveRequestData data = new LeaveRequestData(
                11L, 5L, monday, monday, "Reason");

        assertThrows(IllegalArgumentException.class,
                () -> leaveRequestService.submitLeaveRequest(data));

        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    void rejectsReviewByEmployeeRole() {

        LeaveRequest request = new LeaveRequest();
        request.setStatus(LeaveStatus.PENDING);

        User reviewer = new User();
        reviewer.setRole(Role.EMPLOYEE);
        reviewer.setEnabled(true);

        when(leaveRequestRepository.findByIdForUpdate(23L))
                .thenReturn(Optional.of(request));

        when(userRepository.findById(9L))
                .thenReturn(Optional.of(reviewer));

        assertThrows(IllegalArgumentException.class,
                () -> leaveRequestService.rejectLeaveRequest(23L, 9L));

        verify(leaveRequestRepository, never()).save(any());
        verifyNoInteractions(leaveBalanceRepository);
    }

    @Test
    void rejectsWeekendOnlyLeaveRequest() {

        LocalDate saturday = LocalDate.of(2026, 12, 12);
        LocalDate sunday = LocalDate.of(2026, 12, 13);

        when(employeeRepository.findById(11L))
                .thenReturn(Optional.of(employee));

        when(leaveTypeRepository.findById(5L))
                .thenReturn(Optional.of(leaveType));

        LeaveRequestData data = new LeaveRequestData(
                11L, 5L, saturday, sunday, "Reason");

        assertEquals("The selected dates contain no working days.",
                assertThrows(IllegalArgumentException.class,
                        () -> leaveRequestService.submitLeaveRequest(data))
                        .getMessage());

        verifyNoInteractions(leaveBalanceRepository);
        verify(leaveRequestRepository, never()).save(any());
    }

    @Test
    void excludesWeekendFromLeaveDays() {

        LocalDate friday = LocalDate.of(2026, 12, 11);
        LocalDate monday = LocalDate.of(2026, 12, 14);

        when(employeeRepository.findById(11L))
                .thenReturn(Optional.of(employee));

        when(leaveTypeRepository.findById(5L))
                .thenReturn(Optional.of(leaveType));

        when(leaveBalanceRepository
                .findByEmployeeAndLeaveTypeAndYear(
                        employee, leaveType, 2026))
                .thenReturn(Optional.of(balance));

        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LeaveRequestData data = new LeaveRequestData(
                11L, 5L, friday, monday, "Personal work");

        LeaveRequest result =
                leaveRequestService.submitLeaveRequest(data);

        assertEquals(new BigDecimal("2"), result.getTotalDays());
        assertEquals(LeaveStatus.PENDING, result.getStatus());
        assertEquals(friday, result.getStartDate());
        assertEquals(monday, result.getEndDate());
    }

    @Test
    void preservesSubmittedLeaveRequestDetails() {

        LocalDate date = LocalDate.of(2026, 12, 7);

        when(employeeRepository.findById(11L))
                .thenReturn(Optional.of(employee));

        when(leaveTypeRepository.findById(5L))
                .thenReturn(Optional.of(leaveType));

        when(leaveBalanceRepository
                .findByEmployeeAndLeaveTypeAndYear(
                        employee, leaveType, 2026))
                .thenReturn(Optional.of(balance));

        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LeaveRequestData data = new LeaveRequestData(
                11L, 5L, date, date, "  Medical appointment  ");

        LeaveRequest result =
                leaveRequestService.submitLeaveRequest(data);

        assertSame(employee, result.getEmployee());
        assertSame(leaveType, result.getLeaveType());
        assertEquals(date, result.getStartDate());
        assertEquals(date, result.getEndDate());
        assertEquals("Medical appointment", result.getReason());
        assertEquals(BigDecimal.ONE, result.getTotalDays());
        assertEquals(LeaveStatus.PENDING, result.getStatus());
    }
}
