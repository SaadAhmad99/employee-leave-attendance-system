
package com.elams.employeeleaveattendance.service;

import com.elams.employeeleaveattendance.constants.LeaveBalanceRules;
import com.elams.employeeleaveattendance.entity.Employee;
import com.elams.employeeleaveattendance.entity.LeaveBalance;
import com.elams.employeeleaveattendance.entity.LeaveType;

import com.elams.employeeleaveattendance.repository.EmployeeRepository;
import com.elams.employeeleaveattendance.repository.LeaveBalanceRepository;
import com.elams.employeeleaveattendance.repository.LeaveTypeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class LeaveBalanceService {

    private final LeaveBalanceRepository leaveBalanceRepository;
    private final EmployeeRepository employeeRepository;
    private final LeaveTypeRepository leaveTypeRepository;

    public LeaveBalanceService(
            LeaveBalanceRepository leaveBalanceRepository,
            EmployeeRepository employeeRepository,
            LeaveTypeRepository leaveTypeRepository) {

        this.leaveBalanceRepository = leaveBalanceRepository;
        this.employeeRepository = employeeRepository;
        this.leaveTypeRepository = leaveTypeRepository;
    }

    // Get employee leave balances for a particular year
    public List<LeaveBalance> getEmployeeLeaveBalances(
            Long employeeId,
            Integer year) {

        validateYear(year);

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Employee not found."));

        return leaveBalanceRepository.findByEmployeeAndYear(
                employee, year);
    }

    // Create a new leave balance
    @Transactional
    public LeaveBalance createLeaveBalance(
            Long employeeId,
            Long leaveTypeId,
            Integer year,
            BigDecimal allocatedDays) {

        validateYear(year);
        validateAllocatedDays(allocatedDays);

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Employee not found."));

        if (!Boolean.TRUE.equals(employee.getActive())) {
            throw new IllegalArgumentException(
                    "Cannot allocate leave to an inactive employee.");
        }

        LeaveType leaveType = leaveTypeRepository.findById(leaveTypeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Leave type not found."));

        if (!Boolean.TRUE.equals(leaveType.getActive())) {
            throw new IllegalArgumentException(
                    "Cannot allocate an inactive leave type.");
        }

        if (leaveBalanceRepository
                .findByEmployeeAndLeaveTypeAndYear(
                        employee, leaveType, year)
                .isPresent()) {

            throw new IllegalArgumentException(
                    "Leave balance already exists for this employee, leave type and year.");
        }

        LeaveBalance balance = new LeaveBalance();

        balance.setEmployee(employee);
        balance.setLeaveType(leaveType);
        balance.setYear(year);
        balance.setAllocatedDays(allocatedDays);
        balance.setUsedDays(BigDecimal.ZERO);

        return leaveBalanceRepository.save(balance);
    }

    // Update allocated leave days using a database lock
    @Transactional
    public LeaveBalance updateAllocatedDays(
            Long balanceId,
            BigDecimal newAllocatedDays) {

        validateAllocatedDays(newAllocatedDays);

        LeaveBalance balance = leaveBalanceRepository
                .findByIdForUpdate(balanceId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Leave balance not found."));

        if (balance.getUsedDays() == null) {
            throw new IllegalStateException(
                    "Existing leave balance has invalid used days.");
        }

        if (newAllocatedDays.compareTo(
                balance.getUsedDays()) < 0) {

            throw new IllegalArgumentException(
                    "Allocated days cannot be less than already used days.");
        }

        balance.setAllocatedDays(newAllocatedDays);

        return leaveBalanceRepository.save(balance);
    }

    // Validate leave year
    private void validateYear(Integer year) {

        if (year == null
                || year < LeaveBalanceRules.MIN_LEAVE_YEAR) {

            throw new IllegalArgumentException(
                    "Invalid leave year.");
        }
    }

    // Validate allocated days
    private void validateAllocatedDays(BigDecimal allocatedDays) {

        if (allocatedDays == null
                || allocatedDays.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Allocated days cannot be negative or empty.");
        }

        if (allocatedDays.scale()
                > LeaveBalanceRules.MAX_DECIMAL_PLACES
                || allocatedDays.precision() - allocatedDays.scale()
                > LeaveBalanceRules.MAX_INTEGER_DIGITS) {

            throw new IllegalArgumentException(
                    "Allocated days must have at most "
                            + LeaveBalanceRules.MAX_INTEGER_DIGITS
                            + " integer digits and "
                            + LeaveBalanceRules.MAX_DECIMAL_PLACES
                            + " decimal place.");
        }
    }
}
