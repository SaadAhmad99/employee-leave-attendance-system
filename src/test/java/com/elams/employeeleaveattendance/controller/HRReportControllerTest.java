
package com.elams.employeeleaveattendance.controller;

import com.elams.employeeleaveattendance.entity.Employee;
import com.elams.employeeleaveattendance.entity.LeaveRequest;
import com.elams.employeeleaveattendance.entity.PayrollSummary;

import com.elams.employeeleaveattendance.service.EmployeeService;
import com.elams.employeeleaveattendance.service.AttendanceService;
import com.elams.employeeleaveattendance.service.LeaveRequestService;
import com.elams.employeeleaveattendance.service.PayrollSummaryService;
import com.elams.employeeleaveattendance.service.HRReportService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.ui.ExtendedModelMap;

import java.time.LocalDate;
import java.time.Year;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HRReportControllerTest {

    @Mock
    private EmployeeService employeeService;

    @Mock
    private AttendanceService attendanceService;

    @Mock
    private LeaveRequestService leaveRequestService;

    @Mock
    private PayrollSummaryService payrollSummaryService;

    private HRReportController controller;

    @BeforeEach
    void setUp() {

        HRReportService hrReportService =
                new HRReportService(
                        employeeService,
                        attendanceService,
                        leaveRequestService,
                        payrollSummaryService);

        controller = new HRReportController(hrReportService);
    }

    @Test
    void displaysReportsWithExplicitFilters() {

        LocalDate date = LocalDate.of(2026, 12, 7);

        List<Employee> employees = List.of(new Employee());

        List<LeaveRequest> leaveRequests =
                List.of(new LeaveRequest());

        List<PayrollSummary> payrollSummaries =
                List.of(new PayrollSummary());

        when(employeeService.getAllEmployees())
                .thenReturn(employees);

        when(attendanceService.getAttendanceByDate(date))
                .thenReturn(List.of());

        when(leaveRequestService.getAllLeaveRequests())
                .thenReturn(leaveRequests);

        when(payrollSummaryService
                .getMonthlyPayrollSummaries(2026, 12))
                .thenReturn(payrollSummaries);

        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.showReports(
                date, 2026, 12, model);

        assertEquals("hr/reports", view);

        assertEquals(employees,
                model.getAttribute("employees"));

        assertEquals(List.of(),
                model.getAttribute("attendanceRecords"));

        assertEquals(leaveRequests,
                model.getAttribute("leaveRequests"));

        assertEquals(payrollSummaries,
                model.getAttribute("payrollSummaries"));

        assertEquals(date,
                model.getAttribute("selectedDate"));

        assertEquals(2026,
                model.getAttribute("selectedYear"));

        assertEquals(12,
                model.getAttribute("selectedMonth"));

        verify(employeeService).getAllEmployees();

        verify(attendanceService)
                .getAttendanceByDate(date);

        verify(leaveRequestService)
                .getAllLeaveRequests();

        verify(payrollSummaryService)
                .getMonthlyPayrollSummaries(2026, 12);
    }

    @Test
    void usesCurrentDateWhenFiltersAreMissing() {

        LocalDate today = LocalDate.now();
        int currentYear = Year.now().getValue();
        int currentMonth = today.getMonthValue();

        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.showReports(
                null, null, null, model);

        assertEquals("hr/reports", view);

        assertEquals(today,
                model.getAttribute("selectedDate"));

        assertEquals(currentYear,
                model.getAttribute("selectedYear"));

        assertEquals(currentMonth,
                model.getAttribute("selectedMonth"));

        verify(attendanceService)
                .getAttendanceByDate(today);

        verify(payrollSummaryService)
                .getMonthlyPayrollSummaries(
                        currentYear, currentMonth);
    }

    @Test
    void derivesDefaultMonthFromSelectedDate() {

        LocalDate date = LocalDate.of(2024, 3, 15);
        int currentYear = Year.now().getValue();

        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.showReports(
                date, null, null, model);

        assertEquals("hr/reports", view);

        assertEquals(date,
                model.getAttribute("selectedDate"));

        assertEquals(currentYear,
                model.getAttribute("selectedYear"));

        assertEquals(3,
                model.getAttribute("selectedMonth"));

        verify(attendanceService)
                .getAttendanceByDate(date);

        verify(payrollSummaryService)
                .getMonthlyPayrollSummaries(currentYear, 3);
    }

    @Test
    void preservesExplicitYearAndMonthFilters() {

        LocalDate date = LocalDate.of(2026, 12, 7);

        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.showReports(
                date, 2025, 8, model);

        assertEquals("hr/reports", view);

        assertEquals(date,
                model.getAttribute("selectedDate"));

        assertEquals(2025,
                model.getAttribute("selectedYear"));

        assertEquals(8,
                model.getAttribute("selectedMonth"));

        verify(attendanceService)
                .getAttendanceByDate(date);

        verify(payrollSummaryService)
                .getMonthlyPayrollSummaries(2025, 8);
    }
}
