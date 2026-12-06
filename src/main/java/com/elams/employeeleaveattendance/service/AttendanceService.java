
package com.elams.employeeleaveattendance.service;

import com.elams.employeeleaveattendance.entity.AttendanceStatus;
import com.elams.employeeleaveattendance.entity.Attendance;
import com.elams.employeeleaveattendance.entity.Employee;

import com.elams.employeeleaveattendance.repository.AttendanceRepository;
import com.elams.employeeleaveattendance.repository.EmployeeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;

    public AttendanceService(
            AttendanceRepository attendanceRepository,
            EmployeeRepository employeeRepository) {

        this.attendanceRepository = attendanceRepository;
        this.employeeRepository = employeeRepository;
    }

    @Transactional
    public Attendance recordAttendance(
            Long employeeId,
            LocalDate attendanceDate,
            AttendanceStatus status) {

        validateAttendanceInput(attendanceDate, status);

        Employee employee = getActiveEmployee(employeeId);

        validateDuplicateAttendance(employee, attendanceDate);

        Attendance attendance = buildAttendance(
                employee, attendanceDate, status);

        return attendanceRepository.save(attendance);
    }

    private void validateAttendanceInput(
            LocalDate attendanceDate,
            AttendanceStatus status) {

        if (attendanceDate == null) {
            throw new IllegalArgumentException(
                    "Attendance date is required.");
        }

        if (attendanceDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Future attendance dates are not allowed.");
        }

        if (status == null) {
            throw new IllegalArgumentException(
                    "Attendance status is required.");
        }
    }

    private Employee getActiveEmployee(Long employeeId) {

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Employee not found."));

        if (!Boolean.TRUE.equals(employee.getActive())) {
            throw new IllegalArgumentException(
                    "Cannot record attendance for an inactive employee.");
        }

        return employee;
    }

    private void validateDuplicateAttendance(
            Employee employee,
            LocalDate attendanceDate) {

        if (attendanceRepository.existsByEmployeeAndAttendanceDate(
                employee, attendanceDate)) {

            throw new IllegalArgumentException(
                    "Attendance already exists for this employee on this date.");
        }
    }

    private Attendance buildAttendance(
            Employee employee,
            LocalDate attendanceDate,
            AttendanceStatus status) {

        Attendance attendance = new Attendance();

        attendance.setEmployee(employee);
        attendance.setAttendanceDate(attendanceDate);
        attendance.setStatus(status);

        return attendance;
    }

    // Update existing attendance
    @Transactional
    public Attendance updateAttendance(
            Long attendanceId,
            AttendanceStatus newStatus) {

        if (newStatus == null) {
            throw new IllegalArgumentException(
                    "Attendance status is required.");
        }

        Attendance attendance = attendanceRepository.findById(attendanceId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Attendance record not found."));

        attendance.setStatus(newStatus);

        return attendanceRepository.save(attendance);
    }

    // Get attendance by employee
    public List<Attendance> getAttendanceByEmployee(Long employeeId) {

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Employee not found."));

        return attendanceRepository.findByEmployee(employee);
    }

    // Get attendance by date
    public List<Attendance> getAttendanceByDate(LocalDate date) {

        if (date == null) {
            throw new IllegalArgumentException(
                    "Attendance date is required.");
        }

        return attendanceRepository.findByAttendanceDate(date);
    }
}
