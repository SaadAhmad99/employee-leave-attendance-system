
package com.elams.employeeleaveattendance.controller;

import com.elams.employeeleaveattendance.config.GlobalViewModelAdvice;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class DashboardControllerTest {

    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new DashboardController())
            .setControllerAdvice(new GlobalViewModelAdvice())
            .setViewResolvers(new InternalResourceViewResolver(
                    "/templates/", ".html"))
            .build();

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void displaysHrAdminDashboard() throws Exception {
        verifyDashboard("admin", "ROLE_HR_ADMIN", true);
    }

    @Test
    void displaysEmployeeDashboard() throws Exception {
        verifyDashboard("employee", "ROLE_EMPLOYEE", false);
    }

    private void verifyDashboard(
            String username, String role, boolean isHrAdmin)
            throws Exception {

        var authentication =
                new UsernamePasswordAuthenticationToken(
                        username,
                        "password",
                        AuthorityUtils.createAuthorityList(role));

        SecurityContextHolder.getContext()
                .setAuthentication(authentication);

        LocalDate today = LocalDate.now();

        mockMvc.perform(get("/dashboard")
                        .principal(authentication))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"))
                .andExpect(model().attribute("isHrAdmin", isHrAdmin))
                .andExpect(model().attribute("username", username))
                .andExpect(model().attribute("currentUsername", username))
                .andExpect(model().attribute("currentYear", today.getYear()))
                .andExpect(model().attribute("currentMonth", today.getMonthValue()));
    }
}
