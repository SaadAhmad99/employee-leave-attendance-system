
package com.elams.employeeleaveattendance;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(properties =
        "spring.datasource.url=jdbc:mysql://localhost:3306/employee_leave_attendance_test")
@ActiveProfiles("integration")
class EmployeeLeaveAttendanceApplicationTests {

    @Test
    void contextLoads() {
    }
}
