
package com.elams.employeeleaveattendance.service;

import com.elams.employeeleaveattendance.entity.Employee;
import com.elams.employeeleaveattendance.entity.PayrollSummary;

import com.elams.employeeleaveattendance.repository.EmployeeRepository;
import com.elams.employeeleaveattendance.repository.PayrollSummaryRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PayrollSummaryService {

    private final PayrollSummaryRepository payrollSummaryRepository;
    private final EmployeeRepository employeeRepository;

    public PayrollSummaryService(
            PayrollSummaryRepository payrollSummaryRepository,
            EmployeeRepository employeeRepository) {

        this.payrollSummaryRepository = payrollSummaryRepository;
        this.employeeRepository = employeeRepository;
    }

    // Create a new monthly payroll summary
    @Transactional
    public PayrollSummary createPayrollSummary(
            Long employeeId,
            Integer month,
            Integer year,
            BigDecimal grossSalary,
            BigDecimal deductions) {

        validatePayrollDetails(month, year, grossSalary, deductions);

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Employee not found."));

        if (!Boolean.TRUE.equals(employee.getActive())) {
            throw new IllegalArgumentException(
                    "Cannot create payroll for an inactive employee.");
        }

        if (payrollSummaryRepository
                .findByEmployeeAndMonthAndYear(employee, month, year)
                .isPresent()) {

            throw new IllegalArgumentException(
                    "Payroll summary already exists for this employee and month.");
        }

        PayrollSummary summary = new PayrollSummary();

        summary.setEmployee(employee);

        applyPayrollDetails(
                summary, month, year, grossSalary, deductions);

        return payrollSummaryRepository.save(summary);
    }

    // Retrieve a payroll summary for one employee and month
    public PayrollSummary getPayrollSummary(
            Long employeeId,
            Integer month,
            Integer year) {

        validateMonthAndYear(month, year);

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Employee not found."));

        return payrollSummaryRepository
                .findByEmployeeAndMonthAndYear(employee, month, year)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Payroll summary not found."));
    }

    // Retrieve payroll summaries for a particular month
    public List<PayrollSummary> getMonthlyPayrollSummaries(
            Integer year,
            Integer month) {

        validateMonthAndYear(month, year);

        return payrollSummaryRepository.findByYearAndMonth(year, month);
    }

    // Update an existing payroll summary
    @Transactional
    public PayrollSummary updatePayrollSummary(
            Long summaryId,
            Integer month,
            Integer year,
            BigDecimal grossSalary,
            BigDecimal deductions) {

        validatePayrollDetails(month, year, grossSalary, deductions);

        PayrollSummary summary = payrollSummaryRepository.findById(summaryId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Payroll summary not found."));

        if (payrollSummaryRepository
                .findByEmployeeAndMonthAndYear(
                        summary.getEmployee(), month, year)
                .filter(existing -> !existing.getId().equals(summaryId))
                .isPresent()) {

            throw new IllegalArgumentException(
                    "Another payroll summary already exists for this employee and month.");
        }

        applyPayrollDetails(
                summary, month, year, grossSalary, deductions);

        return payrollSummaryRepository.save(summary);
    }

    // Apply common payroll details during creation and update
    private void applyPayrollDetails(
            PayrollSummary summary,
            Integer month,
            Integer year,
            BigDecimal grossSalary,
            BigDecimal deductions) {

        BigDecimal netSalary = grossSalary.subtract(deductions);

        validateSalaryPrecision(netSalary, "Net salary");

        summary.setMonth(month);
        summary.setYear(year);
        summary.setGrossSalary(grossSalary);
        summary.setDeductions(deductions);
        summary.setNetSalary(netSalary);
    }

    // Validate month and year
    private void validateMonthAndYear(Integer month, Integer year) {

        if (month == null || month < 1 || month > 12) {
            throw new IllegalArgumentException(
                    "Invalid payroll month.");
        }

        if (year == null || year < 2000) {
            throw new IllegalArgumentException(
                    "Invalid payroll year.");
        }
    }

    // Validate salary precision and scale
    private void validateSalaryPrecision(
            BigDecimal amount,
            String fieldName) {

        if (amount.scale() > 2
                || amount.precision() - amount.scale() > 10) {

            throw new IllegalArgumentException(
                    fieldName + " must have at most 10 integer digits and 2 decimal places.");
        }
    }

    // Validate all payroll information
    private void validatePayrollDetails(
            Integer month,
            Integer year,
            BigDecimal grossSalary,
            BigDecimal deductions) {

        validateMonthAndYear(month, year);

        if (grossSalary == null
                || grossSalary.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Gross salary must be non-negative.");
        }

        validateSalaryPrecision(grossSalary, "Gross salary");

        if (deductions == null
                || deductions.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Deductions must be non-negative.");
        }

        validateSalaryPrecision(deductions, "Deductions");

        if (deductions.compareTo(grossSalary) > 0) {
            throw new IllegalArgumentException(
                    "Deductions cannot exceed gross salary.");
        }
    }
}
