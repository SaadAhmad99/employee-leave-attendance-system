package com.elams.employeeleaveattendance.config;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import java.time.LocalDate;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(annotations = Controller.class)
public class GlobalViewModelAdvice {

    @ModelAttribute
    public void addGlobalViewAttributes(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        boolean authenticated = authentication != null
                && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);

        boolean isHrAdmin = authenticated && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_HR_ADMIN".equals(authority.getAuthority()));

        model.addAttribute("isHrAdmin", isHrAdmin);
        model.addAttribute("username", authenticated ? authentication.getName() : "Guest");
        model.addAttribute("currentUsername", authenticated ? authentication.getName() : "Guest");
        LocalDate today = LocalDate.now();
        model.addAttribute("currentYear", today.getYear());
        model.addAttribute("currentMonth", today.getMonthValue());
    }
}
