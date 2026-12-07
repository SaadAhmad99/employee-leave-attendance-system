
package com.elams.employeeleaveattendance.fault;

import com.elams.employeeleaveattendance.repository.EmployeeRepository;
import com.elams.employeeleaveattendance.repository.PayrollSummaryRepository;
import com.elams.employeeleaveattendance.service.PayrollSummaryService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.CannotGetJdbcConnectionException;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.userdetails.UserDetailsService;

import javax.sql.DataSource;

import java.math.BigDecimal;
import java.sql.SQLTransientConnectionException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest(properties =
        "spring.datasource.url=jdbc:mysql://localhost:3306/employee_leave_attendance_test")
@ActiveProfiles("integration")
class ELAMSFaultTest {

    @Autowired
    private AuthenticationConfiguration authenticationConfiguration;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private DataSource dataSource;

    @Value("${app.admin.username}")
    private String adminUsername;

    @BeforeEach
    void verifyTestDatabase() {

        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);

        assertEquals(
                "employee_leave_attendance_test",
                jdbcTemplate.queryForObject(
                        "SELECT DATABASE()", String.class),
                "Fault tests must use the isolated test database.");
    }

    // FT-01: Invalid login credentials
    @Test
    void rejectsInvalidLoginCredentials() throws Exception {

        assertTrue(userDetailsService
                .loadUserByUsername(adminUsername)
                .isEnabled());

        String invalidPassword = UUID.randomUUID().toString();

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        adminUsername,
                        invalidPassword);

        assertThrows(
                BadCredentialsException.class,
                () -> authenticationConfiguration
                        .getAuthenticationManager()
                        .authenticate(authentication));
    }

    // FT-08: Negative gross salary
    @Test
    void rejectsNegativeGrossSalary() {

        PayrollSummaryRepository payrollRepository =
                mock(PayrollSummaryRepository.class);

        EmployeeRepository employeeRepository =
                mock(EmployeeRepository.class);

        PayrollSummaryService payrollService =
                new PayrollSummaryService(
                        payrollRepository,
                        employeeRepository);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> payrollService.createPayrollSummary(
                        7L,
                        12,
                        2026,
                        new BigDecimal("-50000.00"),
                        BigDecimal.ZERO));

        assertEquals(
                "Gross salary must be non-negative.",
                exception.getMessage());

        verifyNoInteractions(
                employeeRepository,
                payrollRepository);
    }

    // FT-10: Database connection failure
    @Test
    void detectsDatabaseConnectionFailure() throws Exception {

        DataSource faultyDataSource = mock(DataSource.class);

        SQLTransientConnectionException simulatedFailure =
                new SQLTransientConnectionException(
                        "Simulated database connection failure",
                        "08001");

        when(faultyDataSource.getConnection())
                .thenThrow(simulatedFailure);

        JdbcTemplate jdbcTemplate =
                new JdbcTemplate(faultyDataSource);

        CannotGetJdbcConnectionException exception = assertThrows(
                CannotGetJdbcConnectionException.class,
                () -> jdbcTemplate.queryForObject(
                        "SELECT 1",
                        Integer.class));

        assertSame(
                simulatedFailure,
                exception.getCause());

        verify(faultyDataSource).getConnection();
    }

    // FT-11: Database connection recovery
    @Test
    void restoresDatabaseAccessAfterConnectionFailure()
            throws Exception {

        DataSource recoveringDataSource =
                mock(DataSource.class);

        when(recoveringDataSource.getConnection())
                .thenThrow(new SQLTransientConnectionException(
                        "Simulated temporary connection failure",
                        "08001"))
                .thenAnswer(invocation ->
                        dataSource.getConnection());

        JdbcTemplate jdbcTemplate =
                new JdbcTemplate(recoveringDataSource);

        // First database operation must fail.
        assertThrows(
                CannotGetJdbcConnectionException.class,
                () -> jdbcTemplate.queryForObject(
                        "SELECT 1",
                        Integer.class));

        // Next operation uses the real test database.
        String databaseName = jdbcTemplate.queryForObject(
                "SELECT DATABASE()",
                String.class);

        assertEquals(
                "employee_leave_attendance_test",
                databaseName);

        assertEquals(
                Integer.valueOf(1),
                jdbcTemplate.queryForObject(
                        "SELECT 1",
                        Integer.class));

        verify(recoveringDataSource, times(3))
                .getConnection();
    }
}
