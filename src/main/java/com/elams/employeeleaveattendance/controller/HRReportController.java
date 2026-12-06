
package com.elams.employeeleaveattendance.controller;

import com.elams.employeeleaveattendance.service.HRReportService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.Year;

@Controller
@RequestMapping("/hr/reports")
public class HRReportController {

    private final HRReportService hrReportService;

    public HRReportController(
            HRReportService hrReportService) {

        this.hrReportService = hrReportService;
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

        HRReportService.HRReportData reportData =
                hrReportService.getReportData(
                        date, year, month);

        model.addAttribute(
                "employees", reportData.employees());

        model.addAttribute(
                "attendanceRecords",
                reportData.attendanceRecords());

        model.addAttribute(
                "leaveRequests",
                reportData.leaveRequests());

        model.addAttribute(
                "payrollSummaries",
                reportData.payrollSummaries());

        model.addAttribute("selectedDate", date);
        model.addAttribute("selectedYear", year);
        model.addAttribute("selectedMonth", month);

        return "hr/reports";
    }
}
