
package com.elams.employeeleaveattendance.controller;

import com.elams.employeeleaveattendance.dto.AttendanceDTO;
import com.elams.employeeleaveattendance.entity.AttendanceStatus;
import com.elams.employeeleaveattendance.entity.Employee;
import com.elams.employeeleaveattendance.service.AttendanceService;
import com.elams.employeeleaveattendance.service.EmployeeService;
import com.elams.employeeleaveattendance.service.CurrentUserService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttendanceControllerTest {

    @Mock
    private AttendanceService attendanceService;

    @Mock
    private EmployeeService employeeService;

    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private AttendanceController attendanceController;

    @Test
    void displaysAttendanceForm() {
        ExtendedModelMap model = new ExtendedModelMap();

        List<Employee> employees = List.of(new Employee());

        when(employeeService.getActiveEmployees())
                .thenReturn(employees);

        String view = attendanceController.showAttendanceForm(model);

        assertEquals("attendance/form", view);
        assertInstanceOf(AttendanceDTO.class, model.get("attendance"));
        assertEquals(employees, model.get("employees"));
        assertArrayEquals(AttendanceStatus.values(),
                (AttendanceStatus[]) model.get("statuses"));
    }

    @Test
    void redisplaysFormWhenValidationFails() {
        AttendanceDTO dto = new AttendanceDTO();

        BeanPropertyBindingResult result =
                new BeanPropertyBindingResult(dto, "attendance");

        result.rejectValue("employeeId", "required");

        ExtendedModelMap model = new ExtendedModelMap();

        List<Employee> employees = List.of(new Employee());

        when(employeeService.getActiveEmployees())
                .thenReturn(employees);

        String view = attendanceController.recordAttendance(
                dto, result, model);

        assertEquals("attendance/form", view);
        assertEquals(employees, model.get("employees"));
        assertArrayEquals(AttendanceStatus.values(),
                (AttendanceStatus[]) model.get("statuses"));

        verifyNoInteractions(attendanceService);
    }

    @Test
    void redisplaysFormWhenServiceRejectsAttendance() {
        AttendanceDTO dto = validAttendance();

        BeanPropertyBindingResult result =
                new BeanPropertyBindingResult(dto, "attendance");

        ExtendedModelMap model = new ExtendedModelMap();

        List<Employee> employees = List.of(new Employee());

        when(employeeService.getActiveEmployees())
                .thenReturn(employees);

        when(attendanceService.recordAttendance(
                dto.getEmployeeId(),
                dto.getAttendanceDate(),
                dto.getStatus()))
                .thenThrow(new IllegalArgumentException(
                        "Attendance already exists."));

        String view = attendanceController.recordAttendance(
                dto, result, model);

        assertEquals("attendance/form", view);
        assertTrue(result.hasErrors());
        assertEquals(employees, model.get("employees"));
        assertArrayEquals(AttendanceStatus.values(),
                (AttendanceStatus[]) model.get("statuses"));
    }

    @Test
    void redirectsAfterSuccessfulAttendanceRecording() {
        AttendanceDTO dto = validAttendance();

        BeanPropertyBindingResult result =
                new BeanPropertyBindingResult(dto, "attendance");

        ExtendedModelMap model = new ExtendedModelMap();

        String view = attendanceController.recordAttendance(
                dto, result, model);

        assertEquals("redirect:/attendance", view);

        verify(attendanceService).recordAttendance(
                dto.getEmployeeId(),
                dto.getAttendanceDate(),
                dto.getStatus());

        verifyNoInteractions(employeeService);
    }

    private AttendanceDTO validAttendance() {
        AttendanceDTO dto = new AttendanceDTO();
        dto.setEmployeeId(10L);
        dto.setAttendanceDate(LocalDate.now());
        dto.setStatus(AttendanceStatus.PRESENT);
        return dto;
    }
}
