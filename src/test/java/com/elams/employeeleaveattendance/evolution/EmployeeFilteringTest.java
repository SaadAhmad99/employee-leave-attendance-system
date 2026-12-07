
package com.elams.employeeleaveattendance.evolution;

import com.elams.employeeleaveattendance.entity.Employee;
import com.elams.employeeleaveattendance.repository.EmployeeRepository;
import com.elams.employeeleaveattendance.service.EmployeeService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties =
        "spring.datasource.url=jdbc:mysql://localhost:3306/employee_leave_attendance_test")
@ActiveProfiles("integration")
@Transactional
class EmployeeFilteringTest {

    @Autowired
    private EmployeeService employeeService;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void retrievesOnlyActiveEmployees() {

        assertEquals(
                "employee_leave_attendance_test",
                jdbcTemplate.queryForObject(
                        "SELECT DATABASE()", String.class));

        Employee activeEmployee = createEmployee(true);

        Employee inactiveEmployee = createEmployee(false);

        List<Employee> results =
                employeeService.getActiveEmployees();

        assertTrue(results.stream()
                .anyMatch(employee -> employee.getId()
                        .equals(activeEmployee.getId())));

        assertFalse(results.stream()
                .anyMatch(employee -> employee.getId()
                        .equals(inactiveEmployee.getId())));

        assertTrue(results.stream()
                .allMatch(employee ->
                        Boolean.TRUE.equals(employee.getActive())));
    }

    private Employee createEmployee(boolean active) {

        String uniqueId = UUID.randomUUID()
                .toString().substring(0, 12);

        Employee employee = new Employee();

        employee.setEmployeeCode("CR-" + uniqueId);
        employee.setFullName("Change Request Employee");
        employee.setEmail(uniqueId + "@example.com");
        employee.setDepartment("IT");
        employee.setJoiningDate(LocalDate.now());
        employee.setMonthlySalary(new BigDecimal("50000.00"));
        employee.setActive(active);

        return employeeRepository.saveAndFlush(employee);
    }
}
