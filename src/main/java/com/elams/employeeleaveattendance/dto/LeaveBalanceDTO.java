
package com.elams.employeeleaveattendance.dto;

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
    @Min(value = 2000, message = "Year must be 2000 or later.")
    private Integer year;

    @NotNull(message = "Allocated days are required.")
    @DecimalMin(value = "0.0", message = "Allocated days cannot be negative.")
    @Digits(integer = 4, fraction = 1,
            message = "Allocated days can have at most 4 integer digits and 1 decimal place.")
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
