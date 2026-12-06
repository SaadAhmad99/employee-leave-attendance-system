
package com.elams.employeeleaveattendance.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class PayrollSummaryDTO {

    @NotNull(message = "Employee ID is required.")
    private Long employeeId;

    @NotNull(message = "Payroll month is required.")
    @Min(value = 1, message = "Month must be between 1 and 12.")
    @Max(value = 12, message = "Month must be between 1 and 12.")
    private Integer month;

    @NotNull(message = "Payroll year is required.")
    @Min(value = 2000, message = "Year must be 2000 or later.")
    private Integer year;

    @NotNull(message = "Gross salary is required.")
    @DecimalMin(value = "0.0", message = "Gross salary cannot be negative.")
    @Digits(integer = 10, fraction = 2,
            message = "Gross salary can have at most 10 integer digits and 2 decimal places.")
    private BigDecimal grossSalary;

    @NotNull(message = "Deductions are required.")
    @DecimalMin(value = "0.0", message = "Deductions cannot be negative.")
    @Digits(integer = 10, fraction = 2,
            message = "Deductions can have at most 10 integer digits and 2 decimal places.")
    private BigDecimal deductions;

    public PayrollSummaryDTO() {
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public Integer getMonth() {
        return month;
    }

    public void setMonth(Integer month) {
        this.month = month;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public BigDecimal getGrossSalary() {
        return grossSalary;
    }

    public void setGrossSalary(BigDecimal grossSalary) {
        this.grossSalary = grossSalary;
    }

    public BigDecimal getDeductions() {
        return deductions;
    }

    public void setDeductions(BigDecimal deductions) {
        this.deductions = deductions;
    }
}
