
package com.elams.employeeleaveattendance.dto;

import com.elams.employeeleaveattendance.constants.LeaveBalanceRules;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class LeaveBalanceDTO {

    @NotNull(message = "Employee ID is required.")
    private Long employeeId;

    @NotNull(message = "Leave type ID is required.")
    private Long leaveTypeId;

    @NotNull(message = "Year is required.")
    @Min(
            value = LeaveBalanceRules.MIN_LEAVE_YEAR,
            message = "Year must be "
                    + LeaveBalanceRules.MIN_LEAVE_YEAR
                    + " or later.")
    private Integer year;

    @NotNull(message = "Allocated days are required.")
    @DecimalMin(
            value = "0.0",
            message = "Allocated days cannot be negative.")
    @Digits(
            integer = LeaveBalanceRules.MAX_INTEGER_DIGITS,
            fraction = LeaveBalanceRules.MAX_DECIMAL_PLACES,
            message = "Allocated days can have at most "
                    + LeaveBalanceRules.MAX_INTEGER_DIGITS
                    + " integer digits and "
                    + LeaveBalanceRules.MAX_DECIMAL_PLACES
                    + " decimal place.")
    private BigDecimal allocatedDays;

    public LeaveBalanceDTO() {
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public Long getLeaveTypeId() {
        return leaveTypeId;
    }

    public void setLeaveTypeId(Long leaveTypeId) {
        this.leaveTypeId = leaveTypeId;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public BigDecimal getAllocatedDays() {
        return allocatedDays;
    }

    public void setAllocatedDays(BigDecimal allocatedDays) {
        this.allocatedDays = allocatedDays;
    }
}
