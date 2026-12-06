
package com.elams.employeeleaveattendance.controller;

import com.elams.employeeleaveattendance.dto.LeaveBalanceDTO;
import com.elams.employeeleaveattendance.entity.Employee;
import com.elams.employeeleaveattendance.service.LeaveBalanceService;
import com.elams.employeeleaveattendance.service.EmployeeService;
import com.elams.employeeleaveattendance.service.LeaveTypeService;
import com.elams.employeeleaveattendance.service.CurrentUserService;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Year;
import java.util.NoSuchElementException;

@Controller
@RequestMapping("/leave-balances")
public class LeaveBalanceController {

    private final LeaveBalanceService leaveBalanceService;
    private final EmployeeService employeeService;
    private final LeaveTypeService leaveTypeService;
    private final CurrentUserService currentUserService;

    public LeaveBalanceController(
            LeaveBalanceService leaveBalanceService,
            EmployeeService employeeService,
            LeaveTypeService leaveTypeService,
            CurrentUserService currentUserService) {

        this.leaveBalanceService = leaveBalanceService;
        this.employeeService = employeeService;
        this.leaveTypeService = leaveTypeService;
        this.currentUserService = currentUserService;
    }

    // Logged-in employee's own balances
    @GetMapping("/my")
    public String getMyLeaveBalances(
            Authentication authentication,
            @RequestParam(required = false) Integer year,
            Model model) {

        if (year == null) {
            year = Year.now().getValue();
        }

        Employee employee =
                currentUserService.getCurrentEmployee(authentication);

        model.addAttribute("leaveBalances",
                leaveBalanceService.getEmployeeLeaveBalances(
                        employee.getId(), year));

        model.addAttribute("employee", employee);
        model.addAttribute("selectedYear", year);
        model.addAttribute("isHrAdmin", false);

        return "leave-balances/list";
    }

    // HR/Admin views a selected employee's balances
    @GetMapping("/employee/{employeeId}")
    public String getEmployeeLeaveBalances(
            @PathVariable Long employeeId,
            @RequestParam(required = false) Integer year,
            Model model) {

        if (year == null) {
            year = Year.now().getValue();
        }

        model.addAttribute("leaveBalances",
                leaveBalanceService.getEmployeeLeaveBalances(employeeId, year));

        model.addAttribute("employee",
                employeeService.getEmployeeById(employeeId)
                        .orElseThrow(() -> new NoSuchElementException(
                                "Employee not found.")));

        model.addAttribute("selectedYear", year);
        model.addAttribute("isHrAdmin", true);

        return "leave-balances/list";
    }

    // Display create form
    @GetMapping("/new")
    public String showCreateForm(Model model) {

        model.addAttribute("leaveBalance", new LeaveBalanceDTO());
        model.addAttribute("employees", employeeService.getActiveEmployees());
        model.addAttribute("leaveTypes", leaveTypeService.getActiveLeaveTypes());

        return "leave-balances/form";
    }

    // Create a leave balance
    @PostMapping
    public String createLeaveBalance(
            @Valid @ModelAttribute("leaveBalance") LeaveBalanceDTO leaveBalanceDTO,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("employees", employeeService.getActiveEmployees());
            model.addAttribute("leaveTypes", leaveTypeService.getActiveLeaveTypes());
            return "leave-balances/form";
        }

        try {
            leaveBalanceService.createLeaveBalance(
                    leaveBalanceDTO.getEmployeeId(),
                    leaveBalanceDTO.getLeaveTypeId(),
                    leaveBalanceDTO.getYear(),
                    leaveBalanceDTO.getAllocatedDays()
            );

            return "redirect:/leave-balances/employee/"
                    + leaveBalanceDTO.getEmployeeId()
                    + "?year=" + leaveBalanceDTO.getYear();

        } catch (IllegalArgumentException exception) {

            result.reject("leaveBalance.error", exception.getMessage());

            model.addAttribute("employees", employeeService.getActiveEmployees());
            model.addAttribute("leaveTypes", leaveTypeService.getActiveLeaveTypes());

            return "leave-balances/form";
        }
    }

    // Update allocated leave days
    @PostMapping("/update/{id}")
    public String updateAllocatedDays(
            @PathVariable Long id,
            @RequestParam BigDecimal allocatedDays,
            @RequestParam Long employeeId,
            @RequestParam Integer year) {

        leaveBalanceService.updateAllocatedDays(id, allocatedDays);

        return "redirect:/leave-balances/employee/"
                + employeeId + "?year=" + year;
    }
}
