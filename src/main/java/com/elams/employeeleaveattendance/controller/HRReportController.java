
package com.elams.employeeleaveattendance.controller;

import com.elams.employeeleaveattendance.service.EmployeeService;
import com.elams.employeeleaveattendance.service.AttendanceService;
import com.elams.employeeleaveattendance.service.LeaveRequestService;
import com.elams.employeeleaveattendance.service.PayrollSummaryService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.Year;

@Controller
@RequestMapping("/hr/reports")
public class HRReportController {

    private final EmployeeService employeeService;
    private final AttendanceService attendanceService;
    private final LeaveRequestService leaveRequestService;
    private final PayrollSummaryService payrollSummaryService;

    public HRReportController(
            EmployeeService employeeService,
            AttendanceService attendanceService,
            LeaveRequestService leaveRequestService,
            PayrollSummaryService payrollSummaryService) {

        this.employeeService = employeeService;
        this.attendanceService = attendanceService;
        this.leaveRequestService = leaveRequestService;
        this.payrollSummaryService = payrollSummaryService;
    }

    // Display HR reports
    @GetMapping
    public String showReports(
            @RequestParam(required = false) LocalDate date,
            @RequestParam(required = false) Integer year,
            @RequestParam(required = false) Integer month,
            Model model) {

        if (date == null) {
            date = LocalDate.now();
        }

        if (year == null) {
            year = Year.now().getValue();
        }

        if (month == null) {
            month = date.getMonthValue();
        }

        model.addAttribute(
                "employees",
                employeeService.getAllEmployees()
        );

        model.addAttribute(
                "attendanceRecords",
                attendanceService.getAttendanceByDate(date)
        );

        model.addAttribute(
                "leaveRequests",
                leaveRequestService.getAllLeaveRequests()
        );

        model.addAttribute(
                "payrollSummaries",
                payrollSummaryService.getMonthlyPayrollSummaries(year, month)
        );

        model.addAttribute("selectedDate", date);
        model.addAttribute("selectedYear", year);
        model.addAttribute("selectedMonth", month);

        return "hr/reports";
    }
}
