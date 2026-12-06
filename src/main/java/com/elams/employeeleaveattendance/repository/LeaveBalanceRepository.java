
package com.elams.employeeleaveattendance.repository;

import com.elams.employeeleaveattendance.entity.LeaveBalance;
import com.elams.employeeleaveattendance.entity.Employee;
import com.elams.employeeleaveattendance.entity.LeaveType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

public interface LeaveBalanceRepository
        extends JpaRepository<LeaveBalance, Long> {

    Optional<LeaveBalance> findByEmployeeAndLeaveTypeAndYear(
            Employee employee,
            LeaveType leaveType,
            Integer year);

    List<LeaveBalance> findByEmployeeAndYear(
            Employee employee,
            Integer year);

    // Lock a specific balance while it is being updated
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT lb FROM LeaveBalance lb WHERE lb.id = :balanceId")
    Optional<LeaveBalance> findByIdForUpdate(
            @Param("balanceId") Long balanceId);

    // Lock the balance for a particular employee, leave type and year
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT lb FROM LeaveBalance lb "
            + "WHERE lb.employee = :employee "
            + "AND lb.leaveType = :leaveType "
            + "AND lb.year = :year")
    Optional<LeaveBalance> findByEmployeeAndLeaveTypeAndYearForUpdate(
            @Param("employee") Employee employee,
            @Param("leaveType") LeaveType leaveType,
            @Param("year") Integer year);
}
