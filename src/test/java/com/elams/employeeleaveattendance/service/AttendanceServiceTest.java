package com.elams.employeeleaveattendance.service;

import com.elams.employeeleaveattendance.entity.Attendance;
import com.elams.employeeleaveattendance.entity.AttendanceStatus;
import com.elams.employeeleaveattendance.entity.Employee;
import com.elams.employeeleaveattendance.repository.AttendanceRepository;
import com.elams.employeeleaveattendance.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {
    @Mock private AttendanceRepository attendanceRepository;
    @Mock private EmployeeRepository employeeRepository;
    @InjectMocks private AttendanceService attendanceService;
    private Employee employee;

    @BeforeEach
    void setUp() {
        employee = new Employee();
        employee.setId(10L);
        employee.setActive(true);
    }

    @Test
    void recordsAttendanceForActiveEmployee() {
        LocalDate date = LocalDate.now().minusDays(1);
        when(employeeRepository.findById(10L)).thenReturn(Optional.of(employee));
        when(attendanceRepository.existsByEmployeeAndAttendanceDate(employee, date)).thenReturn(false);
        when(attendanceRepository.save(any(Attendance.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Attendance result = attendanceService.recordAttendance(10L, date, AttendanceStatus.PRESENT);

        assertEquals(employee, result.getEmployee());
        assertEquals(date, result.getAttendanceDate());
        assertEquals(AttendanceStatus.PRESENT, result.getStatus());
        verify(attendanceRepository).save(any(Attendance.class));
    }

    @Test
    void rejectsDuplicateAttendance() {
        LocalDate date = LocalDate.now().minusDays(1);
        when(employeeRepository.findById(10L)).thenReturn(Optional.of(employee));
        when(attendanceRepository.existsByEmployeeAndAttendanceDate(employee, date)).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> attendanceService.recordAttendance(10L, date, AttendanceStatus.LATE));
        verify(attendanceRepository, never()).save(any());
    }

    @Test
    void rejectsFutureAttendanceDate() {
        assertThrows(IllegalArgumentException.class,
                () -> attendanceService.recordAttendance(10L, LocalDate.now().plusDays(1), AttendanceStatus.PRESENT));
        verifyNoInteractions(employeeRepository, attendanceRepository);
    }

    @Test
    void rejectsAttendanceForInactiveEmployee() {
        employee.setActive(false);
        when(employeeRepository.findById(10L)).thenReturn(Optional.of(employee));

        assertThrows(IllegalArgumentException.class,
                () -> attendanceService.recordAttendance(10L, LocalDate.now().minusDays(1), AttendanceStatus.PRESENT));
        verify(attendanceRepository, never()).save(any());
    }

@Test
void rejectsMissingAttendanceDate() {
    assertEquals("Attendance date is required.",
            assertThrows(IllegalArgumentException.class,
                    () -> attendanceService.recordAttendance(
                            10L, null, AttendanceStatus.PRESENT))
                    .getMessage());

    verifyNoInteractions(employeeRepository, attendanceRepository);
}

@Test
void rejectsMissingAttendanceStatus() {
    assertEquals("Attendance status is required.",
            assertThrows(IllegalArgumentException.class,
                    () -> attendanceService.recordAttendance(
                            10L, LocalDate.now(), null))
                    .getMessage());

    verifyNoInteractions(employeeRepository, attendanceRepository);
}

@Test
void rejectsMissingEmployee() {
    when(employeeRepository.findById(10L))
            .thenReturn(Optional.empty());

    assertEquals("Employee not found.",
            assertThrows(IllegalArgumentException.class,
                    () -> attendanceService.recordAttendance(
                            10L, LocalDate.now(),
                            AttendanceStatus.PRESENT))
                    .getMessage());

    verifyNoInteractions(attendanceRepository);
}

}
