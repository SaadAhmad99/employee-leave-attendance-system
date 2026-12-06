
package com.elams.employeeleaveattendance.service;

import com.elams.employeeleaveattendance.entity.LeaveType;
import com.elams.employeeleaveattendance.repository.LeaveTypeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LeaveTypeService {

    private final LeaveTypeRepository leaveTypeRepository;

    public LeaveTypeService(LeaveTypeRepository leaveTypeRepository) {
        this.leaveTypeRepository = leaveTypeRepository;
    }

    public List<LeaveType> getAllLeaveTypes() {
        return leaveTypeRepository.findAll();
    }

    // Return only active leave types for new leave requests and allocations.
    public List<LeaveType> getActiveLeaveTypes() {
        return leaveTypeRepository.findAll().stream()
                .filter(leaveType -> Boolean.TRUE.equals(leaveType.getActive()))
                .toList();
    }

    @Transactional
    public LeaveType createLeaveType(LeaveType leaveType) {

        if (leaveType == null) {
            throw new IllegalArgumentException(
                    "Leave type information is required.");
        }

        if (leaveType.getName() == null
                || leaveType.getName().isBlank()) {
            throw new IllegalArgumentException(
                    "Leave type name is required.");
        }

        String name = leaveType.getName().trim();

        if (name.length() > 50) {
            throw new IllegalArgumentException(
                    "Leave type name cannot exceed 50 characters.");
        }

        if (leaveType.getDescription() != null
                && leaveType.getDescription().length() > 255) {
            throw new IllegalArgumentException(
                    "Description cannot exceed 255 characters.");
        }

        if (leaveTypeRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException(
                    "This leave type already exists.");
        }

        leaveType.setName(name);

        if (leaveType.getDescription() != null) {
            leaveType.setDescription(
                    leaveType.getDescription().trim());
        }

        leaveType.setActive(true);

        return leaveTypeRepository.save(leaveType);
    }
}
