
package com.elams.employeeleaveattendance.controller;

import com.elams.employeeleaveattendance.dto.AttendanceDTO;
import com.elams.employeeleaveattendance.entity.AttendanceStatus;
import com.elams.employeeleaveattendance.entity.Employee;
import com.elams.employeeleaveattendance.service.AttendanceService;
import com.elams.employeeleaveattendance.service.EmployeeService;
import com.elams.employeeleaveattendance.service.CurrentUserService;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
@RequestMapping("/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final EmployeeService employeeService;
    private final CurrentUserService currentUserService;

    public AttendanceController(
            AttendanceService attendanceService,
            EmployeeService employeeService,
            CurrentUserService currentUserService) {

        this.attendanceService = attendanceService;
        this.employeeService = employeeService;
        this.currentUserService = currentUserService;
    }

    // Display all attendance records for a selected date
    @GetMapping
    public String getAttendanceByDate(
            @RequestParam(required = false) LocalDate date,
            Model model) {

        if (date == null) {
            date = LocalDate.now();
        }

        model.addAttribute("attendanceRecords",
                attendanceService.getAttendanceByDate(date));

        model.addAttribute("selectedDate", date);

        return "attendance/list";
    }

    // Display the attendance recording form
    @GetMapping("/new")
    public String showAttendanceForm(Model model) {

        model.addAttribute("attendance", new AttendanceDTO());
        model.addAttribute("employees", employeeService.getActiveEmployees());
        model.addAttribute("statuses", AttendanceStatus.values());

        return "attendance/form";
    }

    // Record attendance
    @PostMapping
    public String recordAttendance(
            @Valid @ModelAttribute("attendance") AttendanceDTO attendanceDTO,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("employees", employeeService.getActiveEmployees());
            model.addAttribute("statuses", AttendanceStatus.values());

            return "attendance/form";
        }

        try {
            attendanceService.recordAttendance(
                    attendanceDTO.getEmployeeId(),
                    attendanceDTO.getAttendanceDate(),
                    attendanceDTO.getStatus());

            return "redirect:/attendance";

        } catch (IllegalArgumentException exception) {

            result.reject("attendance.error", exception.getMessage());

            model.addAttribute("employees", employeeService.getActiveEmployees());
            model.addAttribute("statuses", AttendanceStatus.values());

            return "attendance/form";
        }
    }

    // Update an existing attendance record
    @PostMapping("/update/{id}")
    public String updateAttendance(
            @PathVariable Long id,
            @RequestParam AttendanceStatus status,
            @RequestParam(required = false) LocalDate date,
            RedirectAttributes redirectAttributes) {

        attendanceService.updateAttendance(id, status);

        if (date != null) {
            redirectAttributes.addAttribute("date", date);
        }

        return "redirect:/attendance";
    }

    // Display attendance records for the logged-in employee
    @GetMapping("/my")
    public String getMyAttendance(
            Authentication authentication,
            Model model) {

        Employee employee = currentUserService.getCurrentEmployee(authentication);

        model.addAttribute("employee", employee);

        model.addAttribute("attendanceRecords",
                attendanceService.getAttendanceByEmployee(employee.getId()));

        return "attendance/employee";
    }
}
