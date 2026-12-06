
package com.elams.employeeleaveattendance.service;

import com.elams.employeeleaveattendance.dto.LeaveRequestData;
import com.elams.employeeleaveattendance.entity.Employee;
import com.elams.employeeleaveattendance.entity.LeaveBalance;
import com.elams.employeeleaveattendance.entity.LeaveRequest;
import com.elams.employeeleaveattendance.entity.LeaveStatus;
import com.elams.employeeleaveattendance.entity.LeaveType;
import com.elams.employeeleaveattendance.entity.Role;
import com.elams.employeeleaveattendance.entity.User;

import com.elams.employeeleaveattendance.repository.EmployeeRepository;
import com.elams.employeeleaveattendance.repository.LeaveBalanceRepository;
import com.elams.employeeleaveattendance.repository.LeaveRequestRepository;
import com.elams.employeeleaveattendance.repository.LeaveTypeRepository;
import com.elams.employeeleaveattendance.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Arrays;
import java.util.Map;
import java.util.TreeMap;

@Service
public class LeaveRequestService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeRepository employeeRepository;
    private final LeaveTypeRepository leaveTypeRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final UserRepository userRepository;

    public LeaveRequestService(
            LeaveRequestRepository leaveRequestRepository,
            EmployeeRepository employeeRepository,
            LeaveTypeRepository leaveTypeRepository,
            LeaveBalanceRepository leaveBalanceRepository,
            UserRepository userRepository) {

        this.leaveRequestRepository = leaveRequestRepository;
        this.employeeRepository = employeeRepository;
        this.leaveTypeRepository = leaveTypeRepository;
        this.leaveBalanceRepository = leaveBalanceRepository;
        this.userRepository = userRepository;
    }

    // Submit a leave request
    @Transactional
    public LeaveRequest submitLeaveRequest(LeaveRequestData data) {

        Long employeeId = data.employeeId();
        Long leaveTypeId = data.leaveTypeId();
        LocalDate startDate = data.startDate();
        LocalDate endDate = data.endDate();
        String reason = data.reason();

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Employee not found."));

        validateActiveEmployee(employee);

        LeaveType leaveType = leaveTypeRepository.findById(leaveTypeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Leave type not found."));

        validateActiveLeaveType(leaveType);

        validateLeaveDates(startDate, endDate);
        validateReason(reason);

        boolean overlappingRequest = leaveRequestRepository
                .existsByEmployeeAndStatusInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                        employee,
                        Arrays.asList(LeaveStatus.PENDING, LeaveStatus.APPROVED),
                        endDate,
                        startDate);

        if (overlappingRequest) {
            throw new IllegalArgumentException(
                    "This leave period overlaps an existing pending or approved request.");
        }

        Map<Integer, BigDecimal> daysByYear =
                calculateWorkingDaysByYear(startDate, endDate);

        BigDecimal totalDays = daysByYear.values().stream()
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalDays.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException(
                    "The selected dates contain no working days.");
        }

        // Check available balance without deducting it
        checkLeaveBalances(employee, leaveType, daysByYear);

        LeaveRequest request = new LeaveRequest();

        request.setEmployee(employee);
        request.setLeaveType(leaveType);
        request.setStartDate(startDate);
        request.setEndDate(endDate);
        request.setTotalDays(totalDays);
        request.setReason(reason.trim());
        request.setStatus(LeaveStatus.PENDING);

        return leaveRequestRepository.save(request);
    }

    // Get all leave requests of an employee
    public List<LeaveRequest> getEmployeeLeaveRequests(
            Long employeeId) {

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Employee not found."));

        return leaveRequestRepository.findByEmployee(employee);
    }

    // Get all pending leave requests
    public List<LeaveRequest> getPendingLeaveRequests() {
        return leaveRequestRepository.findByStatus(LeaveStatus.PENDING);
    }

    // Get all leave requests
    public List<LeaveRequest> getAllLeaveRequests() {
        return leaveRequestRepository.findAll();
    }

    // Approve a leave request
    @Transactional
    public LeaveRequest approveLeaveRequest(
            Long requestId,
            Long reviewerUserId) {

        LeaveRequest request = getPendingRequest(requestId);

        User reviewer = getHrAdmin(reviewerUserId);

        // Recheck employee and leave type status before approval
        validateActiveEmployee(request.getEmployee());
        validateActiveLeaveType(request.getLeaveType());

        Map<Integer, BigDecimal> daysByYear =
                calculateWorkingDaysByYear(
                        request.getStartDate(),
                        request.getEndDate());

        // Lock and check each balance before deducting leave
        for (Map.Entry<Integer, BigDecimal> entry
                : daysByYear.entrySet()) {

            LeaveBalance balance = leaveBalanceRepository
                    .findByEmployeeAndLeaveTypeAndYearForUpdate(
                            request.getEmployee(),
                            request.getLeaveType(),
                            entry.getKey())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Leave balance not found for year "
                                    + entry.getKey() + "."));

            if (balance.getRemainingDays()
                    .compareTo(entry.getValue()) < 0) {

                throw new IllegalArgumentException(
                        "Insufficient leave balance for year "
                                + entry.getKey() + ".");
            }

            BigDecimal updatedUsedDays =
                    balance.getUsedDays().add(entry.getValue());

            balance.setUsedDays(updatedUsedDays);

            leaveBalanceRepository.save(balance);
        }

        // Mark request approved after all balance checks succeed
        request.setStatus(LeaveStatus.APPROVED);
        request.setReviewedBy(reviewer);
        request.setReviewedAt(LocalDateTime.now());

        return leaveRequestRepository.save(request);
    }

    // Reject a leave request
    @Transactional
    public LeaveRequest rejectLeaveRequest(
            Long requestId,
            Long reviewerUserId) {

        LeaveRequest request = getPendingRequest(requestId);

        User reviewer = getHrAdmin(reviewerUserId);

        request.setStatus(LeaveStatus.REJECTED);
        request.setReviewedBy(reviewer);
        request.setReviewedAt(LocalDateTime.now());

        return leaveRequestRepository.save(request);
    }

    // Find a pending request and lock it
    private LeaveRequest getPendingRequest(Long requestId) {

        LeaveRequest request = leaveRequestRepository
                .findByIdForUpdate(requestId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Leave request not found."));

        if (request.getStatus() != LeaveStatus.PENDING) {
            throw new IllegalArgumentException(
                    "This leave request has already been reviewed.");
        }

        return request;
    }

    // Verify that the reviewer is an enabled HR/Admin user
    private User getHrAdmin(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Reviewer not found."));

        if (user.getRole() != Role.HR_ADMIN) {
            throw new IllegalArgumentException(
                    "Only HR/Admin can review leave requests.");
        }

        if (!Boolean.TRUE.equals(user.getEnabled())) {
            throw new IllegalArgumentException(
                    "Disabled HR/Admin accounts cannot review leave requests.");
        }

        return user;
    }

    // Validate that the employee is active
    private void validateActiveEmployee(Employee employee) {

        if (!Boolean.TRUE.equals(employee.getActive())) {
            throw new IllegalArgumentException(
                    "Inactive employees cannot submit or receive approval for leave requests.");
        }
    }

    // Validate that the leave type is active
    private void validateActiveLeaveType(LeaveType leaveType) {

        if (!Boolean.TRUE.equals(leaveType.getActive())) {
            throw new IllegalArgumentException(
                    "This leave type is inactive and cannot be used.");
        }
    }

    // Validate leave dates
    private void validateLeaveDates(
            LocalDate startDate,
            LocalDate endDate) {

        if (startDate == null || endDate == null
                || endDate.isBefore(startDate)) {

            throw new IllegalArgumentException(
                    "Invalid leave dates.");
        }
    }

    // Validate leave reason
    private void validateReason(String reason) {

        if (reason == null || reason.isBlank()) {
            throw new IllegalArgumentException(
                    "Leave reason is required.");
        }

        if (reason.trim().length() > 500) {
            throw new IllegalArgumentException(
                    "Leave reason cannot exceed 500 characters.");
        }
    }

    // Check leave balances when submitting a request
    private void checkLeaveBalances(
            Employee employee,
            LeaveType leaveType,
            Map<Integer, BigDecimal> daysByYear) {

        for (Map.Entry<Integer, BigDecimal> entry
                : daysByYear.entrySet()) {

            LeaveBalance balance = leaveBalanceRepository
                    .findByEmployeeAndLeaveTypeAndYear(
                            employee,
                            leaveType,
                            entry.getKey())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Leave balance not found for year "
                                    + entry.getKey() + "."));

            if (balance.getRemainingDays()
                    .compareTo(entry.getValue()) < 0) {

                throw new IllegalArgumentException(
                        "Insufficient leave balance for year "
                                + entry.getKey() + ".");
            }
        }
    }

    // Calculate working days separately for each year
    private Map<Integer, BigDecimal> calculateWorkingDaysByYear(
            LocalDate startDate,
            LocalDate endDate) {

        // TreeMap keeps years in ascending order
        Map<Integer, BigDecimal> daysByYear = new TreeMap<>();

        LocalDate date = startDate;

        while (!date.isAfter(endDate)) {

            if (isWorkingDay(date)) {

                int year = date.getYear();

                daysByYear.merge(
                        year,
                        BigDecimal.ONE,
                        BigDecimal::add);
            }

            date = date.plusDays(1);
        }

        return daysByYear;
    }

    private boolean isWorkingDay(LocalDate date) {

        DayOfWeek day = date.getDayOfWeek();

        return day != DayOfWeek.SATURDAY
                && day != DayOfWeek.SUNDAY;
    }
}
