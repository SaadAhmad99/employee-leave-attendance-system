
package com.elams.employeeleaveattendance.controller;

import com.elams.employeeleaveattendance.entity.LeaveType;
import com.elams.employeeleaveattendance.service.LeaveTypeService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/leave-types")
public class LeaveTypeController {

    private final LeaveTypeService leaveTypeService;

    public LeaveTypeController(LeaveTypeService leaveTypeService) {
        this.leaveTypeService = leaveTypeService;
    }

    @GetMapping
    public String listLeaveTypes(Model model) {

        model.addAttribute(
                "leaveTypes",
                leaveTypeService.getAllLeaveTypes()
        );

        return "leave-types/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {

        model.addAttribute("leaveType", new LeaveType());

        return "leave-types/form";
    }

    @PostMapping
    public String createLeaveType(
            @Valid @ModelAttribute("leaveType") LeaveType leaveType,
            BindingResult result) {

        if (result.hasErrors()) {
            return "leave-types/form";
        }

        try {
            leaveTypeService.createLeaveType(leaveType);

            return "redirect:/leave-types";

        } catch (IllegalArgumentException exception) {

            result.rejectValue(
                    "name",
                    "leaveType.name",
                    exception.getMessage()
            );

            return "leave-types/form";
        }
    }
}
