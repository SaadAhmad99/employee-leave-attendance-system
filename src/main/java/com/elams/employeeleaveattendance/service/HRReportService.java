
package com.elams.employeeleaveattendance.service;

import com.elams.employeeleaveattendance.entity.Employee;
import com.elams.employeeleaveattendance.entity.Attendance;
import com.elams.employeeleaveattendance.entity.LeaveRequest;
import com.elams.employeeleaveattendance.entity.PayrollSummary;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class HRReportService {

    private final EmployeeService employeeService;
    private final AttendanceService attendanceService;
    private final LeaveRequestService leaveRequestService;
    private final PayrollSummaryService payrollSummaryService;

    public HRReportService(
            EmployeeService employeeService,
            AttendanceService attendanceService,
            LeaveRequestService leaveRequestService,
            PayrollSummaryService payrollSummaryService) {

        this.employeeService = employeeService;
        this.attendanceService = attendanceService;
        this.leaveRequestService = leaveRequestService;
        this.payrollSummaryService = payrollSummaryService;
    }

    // Aggregate data required for HR reports
    public HRReportData getReportData(
            LocalDate date,
            Integer year,
            Integer month) {

        return new HRReportData(
                employeeService.getAllEmployees(),
                attendanceService.getAttendanceByDate(date),
                leaveRequestService.getAllLeaveRequests(),
                payrollSummaryService.getMonthlyPayrollSummaries(
                        year, month));
    }

    public record HRReportData(
            List<Employee> employees,
            List<Attendance> attendanceRecords,
            List<LeaveRequest> leaveRequests,
            List<PayrollSummary> payrollSummaries) {
    }
}
