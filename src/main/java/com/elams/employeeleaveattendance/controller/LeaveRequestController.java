
package com.elams.employeeleaveattendance.controller;

import com.elams.employeeleaveattendance.dto.LeaveRequestDTO;
import com.elams.employeeleaveattendance.dto.LeaveRequestData;
import com.elams.employeeleaveattendance.entity.Employee;
import com.elams.employeeleaveattendance.entity.User;
import com.elams.employeeleaveattendance.service.LeaveRequestService;
import com.elams.employeeleaveattendance.service.LeaveTypeService;
import com.elams.employeeleaveattendance.service.CurrentUserService;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/leave-requests")
public class LeaveRequestController {

    private final LeaveRequestService leaveRequestService;
    private final LeaveTypeService leaveTypeService;
    private final CurrentUserService currentUserService;

    public LeaveRequestController(
            LeaveRequestService leaveRequestService,
            LeaveTypeService leaveTypeService,
            CurrentUserService currentUserService) {

        this.leaveRequestService = leaveRequestService;
        this.leaveTypeService = leaveTypeService;
        this.currentUserService = currentUserService;
    }

    // Display all pending requests (HR/Admin)
    @GetMapping
    public String getPendingRequests(Model model) {

        model.addAttribute(
                "leaveRequests",
                leaveRequestService.getPendingLeaveRequests()
        );

        return "leave-requests/list";
    }

    // Display requests belonging to the logged-in employee
    @GetMapping("/my")
    public String getMyLeaveRequests(
            Authentication authentication,
            Model model) {

        Employee employee =
                currentUserService.getCurrentEmployee(authentication);

        model.addAttribute(
                "leaveRequests",
                leaveRequestService.getEmployeeLeaveRequests(employee.getId())
        );

        model.addAttribute("employee", employee);

        return "leave-requests/my";
    }

    // Display the leave request form
    @GetMapping("/new")
    public String showLeaveRequestForm(Model model) {

        model.addAttribute("leaveRequest", new LeaveRequestDTO());
        model.addAttribute("leaveTypes", leaveTypeService.getActiveLeaveTypes());

        return "leave-requests/form";
    }

    // Submit a request for the currently logged-in employee
    @PostMapping
    public String submitLeaveRequest(
            @Valid @ModelAttribute("leaveRequest") LeaveRequestDTO leaveRequestDTO,
            BindingResult result,
            Model model,
            Authentication authentication) {

        if (result.hasErrors()) {
            model.addAttribute("leaveTypes", leaveTypeService.getActiveLeaveTypes());
            return "leave-requests/form";
        }

        try {

            Employee employee =
                    currentUserService.getCurrentEmployee(authentication);

            LeaveRequestData data = new LeaveRequestData(
                    employee.getId(),
                    leaveRequestDTO.getLeaveTypeId(),
                    leaveRequestDTO.getStartDate(),
                    leaveRequestDTO.getEndDate(),
                    leaveRequestDTO.getReason());

            leaveRequestService.submitLeaveRequest(data);

            return "redirect:/leave-requests/my";

        } catch (IllegalArgumentException exception) {

            result.reject("leaveRequest.error", exception.getMessage());

            model.addAttribute("leaveTypes", leaveTypeService.getActiveLeaveTypes());

            return "leave-requests/form";
        }
    }

    // Approve a request using the logged-in HR/Admin account
    @PostMapping("/approve/{id}")
    public String approveLeaveRequest(
            @PathVariable Long id,
            Authentication authentication) {

        User reviewer = currentUserService.getCurrentUser(authentication);

        leaveRequestService.approveLeaveRequest(id, reviewer.getId());

        return "redirect:/leave-requests";
    }

    // Reject a request using the logged-in HR/Admin account
    @PostMapping("/reject/{id}")
    public String rejectLeaveRequest(
            @PathVariable Long id,
            Authentication authentication) {

        User reviewer = currentUserService.getCurrentUser(authentication);

        leaveRequestService.rejectLeaveRequest(id, reviewer.getId());

        return "redirect:/leave-requests";
    }
}
