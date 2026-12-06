
package com.elams.employeeleaveattendance.controller;

import java.time.YearMonth;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @GetMapping("/dashboard")
    public String showDashboard(
            Authentication authentication,
            Model model) {

        boolean isHrAdmin = authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_HR_ADMIN"));

        YearMonth currentMonth = YearMonth.now();

        model.addAttribute("isHrAdmin", isHrAdmin);
        model.addAttribute("username", authentication.getName());
        model.addAttribute("currentYear", currentMonth.getYear());
        model.addAttribute("currentMonth", currentMonth.getMonthValue());

        return "dashboard";
    }
}
