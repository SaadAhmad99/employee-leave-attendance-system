
package com.elams.employeeleaveattendance.controller;

import com.elams.employeeleaveattendance.dto.PayrollSummaryDTO;
import com.elams.employeeleaveattendance.service.EmployeeService;
import com.elams.employeeleaveattendance.service.PayrollSummaryService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/payroll")
public class PayrollSummaryController {

    private final PayrollSummaryService payrollSummaryService;
    private final EmployeeService employeeService;

    public PayrollSummaryController(
            PayrollSummaryService payrollSummaryService,
            EmployeeService employeeService) {

        this.payrollSummaryService = payrollSummaryService;
        this.employeeService = employeeService;
    }

    // Display monthly payroll summaries
    @GetMapping
    public String getMonthlyPayroll(
            @RequestParam int year,
            @RequestParam int month,
            Model model) {

        model.addAttribute(
                "payrollSummaries",
                payrollSummaryService.getMonthlyPayrollSummaries(year, month)
        );

        model.addAttribute("selectedYear", year);
        model.addAttribute("selectedMonth", month);

        return "payroll/list";
    }

    // Display payroll creation form
    @GetMapping("/new")
    public String showCreateForm(Model model) {

        model.addAttribute("payroll", new PayrollSummaryDTO());
        model.addAttribute("employees", employeeService.getActiveEmployees());

        return "payroll/form";
    }

    // Create payroll summary
    @PostMapping
    public String createPayroll(
            @Valid @ModelAttribute("payroll") PayrollSummaryDTO payrollDTO,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("employees", employeeService.getActiveEmployees());
            return "payroll/form";
        }

        try {
            payrollSummaryService.createPayrollSummary(
                    payrollDTO.getEmployeeId(),
                    payrollDTO.getMonth(),
                    payrollDTO.getYear(),
                    payrollDTO.getGrossSalary(),
                    payrollDTO.getDeductions()
            );

            return "redirect:/payroll?year="
                    + payrollDTO.getYear()
                    + "&month=" + payrollDTO.getMonth();

        } catch (IllegalArgumentException exception) {

            result.reject("payroll.error", exception.getMessage());
            model.addAttribute("employees", employeeService.getActiveEmployees());

            return "payroll/form";
        }
    }

    // Update payroll summary
    @PostMapping("/update/{id}")
    public String updatePayroll(
            @PathVariable Long id,
            @RequestParam int month,
            @RequestParam int year,
            @RequestParam java.math.BigDecimal grossSalary,
            @RequestParam java.math.BigDecimal deductions) {

        payrollSummaryService.updatePayrollSummary(
                id, month, year, grossSalary, deductions
        );

        return "redirect:/payroll?year=" + year + "&month=" + month;
    }
}
