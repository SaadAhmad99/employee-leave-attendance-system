
package com.elams.employeeleaveattendance.service;

import com.elams.employeeleaveattendance.entity.Employee;
import com.elams.employeeleaveattendance.repository.EmployeeRepository;
import com.elams.employeeleaveattendance.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;

    public EmployeeService(
            EmployeeRepository employeeRepository,
            UserRepository userRepository) {

        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
    }

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    // Return only active employees for forms that create new records.
    public List<Employee> getActiveEmployees() {
        return employeeRepository.findAll().stream()
                .filter(employee -> Boolean.TRUE.equals(employee.getActive()))
                .toList();
    }

    public Optional<Employee> getEmployeeById(Long id) {
        return employeeRepository.findById(id);
    }

    public Optional<Employee> getEmployeeByCode(String employeeCode) {

        if (employeeCode == null || employeeCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Employee code is required.");
        }

        return employeeRepository.findByEmployeeCode(
                employeeCode.trim());
    }

    @Transactional
    public Employee addEmployee(Employee employee) {

        validateEmployee(employee);

        employee.setEmployeeCode(employee.getEmployeeCode().trim());
        employee.setFullName(employee.getFullName().trim());
        employee.setEmail(employee.getEmail().trim());
        employee.setDepartment(employee.getDepartment().trim());

        validateUniqueEmployeeFields(
                employee.getEmployeeCode(),
                employee.getEmail(),
                null);

        employee.setActive(true);

        return employeeRepository.save(employee);
    }

    @Transactional
    public Employee updateEmployee(
            Long id,
            Employee updatedEmployee) {

        validateEmployee(updatedEmployee);

        Employee existingEmployee = employeeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Employee not found."));

        String employeeCode = updatedEmployee.getEmployeeCode().trim();
        String email = updatedEmployee.getEmail().trim();

        validateUniqueEmployeeFields(employeeCode, email, id);

        existingEmployee.setEmployeeCode(employeeCode);
        existingEmployee.setFullName(
                updatedEmployee.getFullName().trim());
        existingEmployee.setEmail(email);
        existingEmployee.setDepartment(
                updatedEmployee.getDepartment().trim());
        existingEmployee.setJoiningDate(
                updatedEmployee.getJoiningDate());
        existingEmployee.setMonthlySalary(
                updatedEmployee.getMonthlySalary());

        return employeeRepository.save(existingEmployee);
    }

    @Transactional
    public void deactivateEmployee(Long id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Employee not found."));

        if (Boolean.FALSE.equals(employee.getActive())) {
            throw new IllegalArgumentException(
                    "Employee is already inactive.");
        }

        employee.setActive(false);
        employeeRepository.save(employee);

        userRepository.findByEmployee_Id(id).ifPresent(user -> {
            user.setEnabled(false);
            userRepository.save(user);
        });
    }

    public List<Employee> searchEmployeesByName(String name) {

        if (name == null || name.isBlank()) {
            return getAllEmployees();
        }

        return employeeRepository.findByFullNameContainingIgnoreCase(
                name.trim());
    }

    public List<Employee> searchEmployeesByDepartment(
            String department) {

        if (department == null || department.isBlank()) {
            return getAllEmployees();
        }

        return employeeRepository.findByDepartmentContainingIgnoreCase(
                department.trim());
    }

    private void validateUniqueEmployeeFields(
            String employeeCode,
            String email,
            Long excludedEmployeeId) {

        if (employeeRepository.findByEmployeeCode(employeeCode)
                .filter(employee -> excludedEmployeeId == null
                        || !employee.getId().equals(excludedEmployeeId))
                .isPresent()) {

            throw new IllegalArgumentException(
                    "Employee code already exists.");
        }

        if (employeeRepository.findByEmail(email)
                .filter(employee -> excludedEmployeeId == null
                        || !employee.getId().equals(excludedEmployeeId))
                .isPresent()) {

            throw new IllegalArgumentException(
                    "Email address already exists.");
        }
    }

    private void validateEmployee(Employee employee) {

        if (employee == null) {
            throw new IllegalArgumentException(
                    "Employee information is required.");
        }

        validateEmployeeCode(employee.getEmployeeCode());
        validateFullName(employee.getFullName());
        validateEmail(employee.getEmail());
        validateDepartment(employee.getDepartment());

        if (employee.getJoiningDate() == null) {
            throw new IllegalArgumentException(
                    "Joining date is required.");
        }

        validateMonthlySalary(employee.getMonthlySalary());
    }

    private void validateEmployeeCode(String employeeCode) {

        if (employeeCode == null || employeeCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Employee code is required.");
        }

        if (employeeCode.trim().length() > 30) {
            throw new IllegalArgumentException(
                    "Employee code cannot exceed 30 characters.");
        }
    }

    private void validateFullName(String fullName) {

        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException(
                    "Employee name is required.");
        }

        if (fullName.trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Employee name cannot exceed 100 characters.");
        }
    }

    private void validateEmail(String email) {

        if (email == null
                || email.isBlank()
                || !email.trim().matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

            throw new IllegalArgumentException(
                    "A valid email address is required.");
        }

        if (email.trim().length() > 150) {
            throw new IllegalArgumentException(
                    "Email address cannot exceed 150 characters.");
        }
    }

    private void validateDepartment(String department) {

        if (department == null || department.isBlank()) {
            throw new IllegalArgumentException(
                    "Department is required.");
        }

        if (department.trim().length() > 100) {
            throw new IllegalArgumentException(
                    "Department cannot exceed 100 characters.");
        }
    }

    private void validateMonthlySalary(BigDecimal salary) {

        if (salary == null
                || salary.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Monthly salary cannot be negative or empty.");
        }

        if (salary.scale() > 2
                || salary.precision() - salary.scale() > 10) {

            throw new IllegalArgumentException(
                    "Salary must have at most 10 digits before and 2 digits after the decimal point.");
        }
    }
}
