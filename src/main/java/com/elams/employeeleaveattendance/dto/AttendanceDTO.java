
package com.elams.employeeleaveattendance.dto;

import com.elams.employeeleaveattendance.entity.AttendanceStatus;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class AttendanceDTO {

    @NotNull(message = "Employee ID is required.")
    private Long employeeId;

    @NotNull(message = "Attendance date is required.")
    private LocalDate attendanceDate;

    @NotNull(message = "Attendance status is required.")
    private AttendanceStatus status;

    public AttendanceDTO() {
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public LocalDate getAttendanceDate() {
        return attendanceDate;
    }

    public void setAttendanceDate(LocalDate attendanceDate) {
        this.attendanceDate = attendanceDate;
    }

    public AttendanceStatus getStatus() {
        return status;
    }

    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }
}
