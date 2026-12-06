
package com.elams.employeeleaveattendance.repository;

import com.elams.employeeleaveattendance.entity.Employee;
import com.elams.employeeleaveattendance.entity.LeaveRequest;
import com.elams.employeeleaveattendance.entity.LeaveStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Collection;
import java.time.LocalDate;
import java.util.Optional;

public interface LeaveRequestRepository
        extends JpaRepository<LeaveRequest, Long> {

    List<LeaveRequest> findByEmployee(Employee employee);

    boolean existsByEmployeeAndStatusInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Employee employee,
            Collection<LeaveStatus> statuses,
            LocalDate requestedEndDate,
            LocalDate requestedStartDate);

    List<LeaveRequest> findByStatus(LeaveStatus status);

    List<LeaveRequest> findByEmployeeAndStatus(
            Employee employee,
            LeaveStatus status);

    // Lock the request while it is being approved or rejected
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.id = :requestId")
    Optional<LeaveRequest> findByIdForUpdate(
            @Param("requestId") Long requestId);
}
