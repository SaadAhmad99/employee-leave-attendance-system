
package com.elams.employeeleaveattendance.integration;

import com.elams.employeeleaveattendance.dto.LeaveRequestData;
import com.elams.employeeleaveattendance.entity.*;
import com.elams.employeeleaveattendance.repository.*;
import com.elams.employeeleaveattendance.service.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties =
        "spring.datasource.url=jdbc:mysql://localhost:3306/employee_leave_attendance_test")
@ActiveProfiles("integration")
@Transactional
class ELAMSIntegrationTest {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private UserAccountService userAccountService;

    @Autowired
    private AttendanceService attendanceService;

    @Autowired
    private LeaveBalanceService leaveBalanceService;

    @Autowired
    private LeaveRequestService leaveRequestService;

    @Autowired
    private PayrollSummaryService payrollSummaryService;

    @Autowired
    private HRReportService hrReportService;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private LeaveTypeRepository leaveTypeRepository;

    @Autowired
    private LeaveBalanceRepository leaveBalanceRepository;

    @Autowired
    private LeaveRequestRepository leaveRequestRepository;

    @Autowired
    private PayrollSummaryRepository payrollRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PersistenceContext
    private EntityManager entityManager;

    private Employee employee;
    private String uniqueCode;

    private static final LocalDate LEAVE_START =
            LocalDate.of(2026, 12, 7);

    private static final LocalDate LEAVE_END =
            LocalDate.of(2026, 12, 8);

    @BeforeEach
    void setUp() {

        // Verify that the correct test database is connected
        String databaseName = (String) entityManager
                .createNativeQuery("SELECT DATABASE()")
                .getSingleResult();

        assertEquals(
                "employee_leave_attendance_test",
                databaseName);

        uniqueCode = UUID.randomUUID()
                .toString().replace("-", "").substring(0, 20);

        Employee testEmployee = new Employee();

        testEmployee.setEmployeeCode("IT-" + uniqueCode);
        testEmployee.setFullName("Integration Test Employee");
        testEmployee.setEmail(uniqueCode + "@example.com");
        testEmployee.setDepartment("IT");
        testEmployee.setJoiningDate(LocalDate.of(2020, 1, 1));
        testEmployee.setMonthlySalary(new BigDecimal("50000.00"));
        testEmployee.setActive(true);

        employee = employeeService.addEmployee(testEmployee);

        entityManager.flush();
    }

    // IT-01: Employee and User Account Creation
    @Test
    void createsEmployeeAndLinkedUserAccount() {

        String username = "test-" + uniqueCode;
        String password = "TestPassword123!";

        User account = userAccountService.createEmployeeAccount(
                employee.getId(), username, password);

        Long employeeId = employee.getId();
        Long accountId = account.getId();

        flushAndClear();

        Employee savedEmployee = employeeRepository
                .findById(employeeId)
                .orElseThrow();

        User savedUser = userRepository
                .findByEmployee_Id(employeeId)
                .orElseThrow();

        assertEquals(accountId, savedUser.getId());
        assertEquals(username, savedUser.getUsername());
        assertEquals(Role.EMPLOYEE, savedUser.getRole());
        assertTrue(savedUser.getEnabled());

        assertEquals(savedEmployee.getId(),
                savedUser.getEmployee().getId());

        assertTrue(passwordEncoder.matches(
                password, savedUser.getPasswordHash()));

        assertNotEquals(
                password, savedUser.getPasswordHash());
    }

    // IT-02: Employee and Attendance Recording
    @Test
    void recordsAndRetrievesEmployeeAttendance() {

        LocalDate date = LocalDate.now().minusDays(1);

        Attendance attendance =
                attendanceService.recordAttendance(
                        employee.getId(),
                        date,
                        AttendanceStatus.PRESENT);

        Long attendanceId = attendance.getId();

        flushAndClear();

        Attendance savedAttendance = attendanceRepository
                .findById(attendanceId)
                .orElseThrow();

        assertEquals(
                employee.getId(),
                savedAttendance.getEmployee().getId());

        assertEquals(date,
                savedAttendance.getAttendanceDate());

        assertEquals(
                AttendanceStatus.PRESENT,
                savedAttendance.getStatus());

        assertTrue(attendanceService
                .getAttendanceByEmployee(employee.getId())
                .stream()
                .anyMatch(record ->
                        record.getId().equals(attendanceId)));
    }

    // IT-03: Leave Submission and Balance Verification
    @Test
    void submitsLeaveWithoutDeductingBalance() {

        LeaveFixture fixture = createLeaveFixture();

        LeaveRequest request =
                submitLeave(fixture.leaveTypeId());

        Long requestId = request.getId();

        flushAndClear();

        LeaveRequest savedRequest = leaveRequestRepository
                .findById(requestId)
                .orElseThrow();

        assertEquals(
                LeaveStatus.PENDING,
                savedRequest.getStatus());

        assertEquals(employee.getId(),
                savedRequest.getEmployee().getId());

        assertEquals(fixture.leaveTypeId(),
                savedRequest.getLeaveType().getId());

        assertEquals(0, savedRequest.getTotalDays()
                .compareTo(new BigDecimal("2")));

        assertBalanceUsed(
                fixture.balanceId(), BigDecimal.ZERO);
    }

    // IT-04: Leave Approval and Balance Deduction
    @Test
    void approvesLeaveAndDeductsBalance() {

        LeaveFixture fixture = createLeaveFixture();

        LeaveRequest request =
                submitLeave(fixture.leaveTypeId());

        User reviewer = createReviewer();

        Long requestId = request.getId();
        Long reviewerId = reviewer.getId();

        leaveRequestService.approveLeaveRequest(
                requestId, reviewerId);

        flushAndClear();

        LeaveRequest approvedRequest = leaveRequestRepository
                .findById(requestId)
                .orElseThrow();

        assertEquals(
                LeaveStatus.APPROVED,
                approvedRequest.getStatus());

        assertEquals(reviewerId,
                approvedRequest.getReviewedBy().getId());

        assertNotNull(approvedRequest.getReviewedAt());

        assertBalanceUsed(
                fixture.balanceId(), new BigDecimal("2.0"));

        LeaveBalance balance = leaveBalanceRepository
                .findById(fixture.balanceId())
                .orElseThrow();

        assertEquals(0, balance.getRemainingDays()
                .compareTo(new BigDecimal("8.0")));
    }

    // IT-05: Leave Rejection and Balance Preservation
    @Test
    void rejectsLeaveWithoutDeductingBalance() {

        LeaveFixture fixture = createLeaveFixture();

        LeaveRequest request =
                submitLeave(fixture.leaveTypeId());

        User reviewer = createReviewer();

        Long requestId = request.getId();

        leaveRequestService.rejectLeaveRequest(
                requestId, reviewer.getId());

        flushAndClear();

        LeaveRequest rejectedRequest = leaveRequestRepository
                .findById(requestId)
                .orElseThrow();

        assertEquals(
                LeaveStatus.REJECTED,
                rejectedRequest.getStatus());

        assertEquals(reviewer.getId(),
                rejectedRequest.getReviewedBy().getId());

        assertNotNull(rejectedRequest.getReviewedAt());

        assertBalanceUsed(
                fixture.balanceId(), BigDecimal.ZERO);
    }

    // IT-06: Payroll Creation and Retrieval
    @Test
    void createsAndRetrievesMonthlyPayroll() {

        PayrollSummary summary =
                payrollSummaryService.createPayrollSummary(
                        employee.getId(),
                        12,
                        2026,
                        new BigDecimal("50000.00"),
                        new BigDecimal("5000.00"));

        Long summaryId = summary.getId();

        flushAndClear();

        PayrollSummary savedSummary = payrollRepository
                .findById(summaryId)
                .orElseThrow();

        assertEquals(
                employee.getId(),
                savedSummary.getEmployee().getId());

        assertEquals(12, savedSummary.getMonth());
        assertEquals(2026, savedSummary.getYear());

        assertEquals(new BigDecimal("50000.00"),
                savedSummary.getGrossSalary());

        assertEquals(new BigDecimal("5000.00"),
                savedSummary.getDeductions());

        assertEquals(new BigDecimal("45000.00"),
                savedSummary.getNetSalary());

        PayrollSummary retrievedSummary =
                payrollSummaryService.getPayrollSummary(
                        employee.getId(), 12, 2026);

        assertEquals(summaryId, retrievedSummary.getId());
    }

    // IT-07: HR Report Data Aggregation
    @Test
    void generatesReportsFromMultipleModules() {

        LocalDate date = LocalDate.now().minusDays(1);

        Attendance attendance =
                attendanceService.recordAttendance(
                        employee.getId(),
                        date,
                        AttendanceStatus.PRESENT);

        LeaveFixture fixture = createLeaveFixture();

        LeaveRequest request =
                submitLeave(fixture.leaveTypeId());

        PayrollSummary payroll =
                payrollSummaryService.createPayrollSummary(
                        employee.getId(),
                        date.getMonthValue(),
                        date.getYear(),
                        new BigDecimal("50000.00"),
                        new BigDecimal("5000.00"));

        Long employeeId = employee.getId();
        Long attendanceId = attendance.getId();
        Long requestId = request.getId();
        Long payrollId = payroll.getId();

        flushAndClear();

        HRReportService.HRReportData report =
                hrReportService.getReportData(
                        date,
                        date.getYear(),
                        date.getMonthValue());

        assertTrue(report.employees().stream()
                .anyMatch(item ->
                        item.getId().equals(employeeId)));

        assertTrue(report.attendanceRecords().stream()
                .anyMatch(item ->
                        item.getId().equals(attendanceId)));

        assertTrue(report.leaveRequests().stream()
                .anyMatch(item ->
                        item.getId().equals(requestId)));

        assertTrue(report.payrollSummaries().stream()
                .anyMatch(item ->
                        item.getId().equals(payrollId)));
    }

    // Create leave type and allocated balance
    private LeaveFixture createLeaveFixture() {

        LeaveType leaveType = new LeaveType();

        leaveType.setName("IT-Leave-" + uniqueCode);
        leaveType.setDescription("Integration testing");
        leaveType.setActive(true);

        leaveType = leaveTypeRepository.save(leaveType);

        LeaveBalance balance =
                leaveBalanceService.createLeaveBalance(
                        employee.getId(),
                        leaveType.getId(),
                        2026,
                        new BigDecimal("10.0"));

        entityManager.flush();

        return new LeaveFixture(
                leaveType.getId(), balance.getId());
    }

    // Submit leave through the actual service
    private LeaveRequest submitLeave(Long leaveTypeId) {

        return leaveRequestService.submitLeaveRequest(
                new LeaveRequestData(
                        employee.getId(),
                        leaveTypeId,
                        LEAVE_START,
                        LEAVE_END,
                        "Integration testing leave"));
    }

    // Create test-only HR reviewer
    private User createReviewer() {

        User reviewer = new User();

        reviewer.setUsername("hr-" + uniqueCode);

        reviewer.setPasswordHash(
                passwordEncoder.encode("TestPassword123!"));

        reviewer.setRole(Role.HR_ADMIN);
        reviewer.setEnabled(true);

        return userRepository.save(reviewer);
    }

    // Verify used leave balance
    private void assertBalanceUsed(
            Long balanceId,
            BigDecimal expectedUsedDays) {

        LeaveBalance balance = leaveBalanceRepository
                .findById(balanceId)
                .orElseThrow();

        assertEquals(0, balance.getUsedDays()
                .compareTo(expectedUsedDays));
    }

    // Force database synchronization and reload
    private void flushAndClear() {

        entityManager.flush();
        entityManager.clear();
    }

    private record LeaveFixture(
            Long leaveTypeId,
            Long balanceId) {
    }
}
