
package com.elams.employeeleaveattendance.repository;

import com.elams.employeeleaveattendance.entity.PayrollSummary;
import com.elams.employeeleaveattendance.entity.Employee;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PayrollSummaryRepository
        extends JpaRepository<PayrollSummary, Long> {

    Optional<PayrollSummary> findByEmployeeAndMonthAndYear(
            Employee employee,
            Integer month,
            Integer year
    );

    List<PayrollSummary> findByYearAndMonth(
            Integer year,
            Integer month
    );
}
