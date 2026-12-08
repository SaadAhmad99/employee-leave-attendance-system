
package com.elams.employeeleaveattendance.dto;

import java.time.LocalDate;

public record LeaveRequestData(
        Long employeeId,
        Long leaveTypeId,
        LocalDate startDate,
        LocalDate endDate,
        String reason) {
}
