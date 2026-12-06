
package com.elams.employeeleaveattendance.controller;

import com.elams.employeeleaveattendance.dto.EmployeeDTO;
import com.elams.employeeleaveattendance.dto.EmployeeAccountDTO;
import com.elams.employeeleaveattendance.entity.Employee;
import com.elams.employeeleaveattendance.service.EmployeeService;
import com.elams.employeeleaveattendance.service.UserAccountService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.NoSuchElementException;

@Controller
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final UserAccountService userAccountService;

    public EmployeeController(
            EmployeeService employeeService,
            UserAccountService userAccountService) {

        this.employeeService = employeeService;
        this.userAccountService = userAccountService;
    }

    @GetMapping
    public String getAllEmployees(Model model) {

        model.addAttribute("employees",
                employeeService.getAllEmployees());

        return "employees/list";
    }

    @GetMapping("/new")
    public String showAddEmployeeForm(Model model) {

        model.addAttribute("employee", new EmployeeDTO());
        model.addAttribute("employeeId", null);

        return "employees/form";
    }

    @PostMapping
    public String addEmployee(
            @Valid @ModelAttribute("employee") EmployeeDTO employeeDTO,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("employeeId", null);
            return "employees/form";
        }

        try {
            Employee employee = convertToEntity(employeeDTO);

            employeeService.addEmployee(employee);

            return "redirect:/employees";

        } catch (IllegalArgumentException exception) {

            result.reject("employee.error", exception.getMessage());
            model.addAttribute("employeeId", null);

            return "employees/form";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditEmployeeForm(
            @PathVariable Long id,
            Model model) {

        Employee employee = employeeService.getEmployeeById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Employee not found."));

        model.addAttribute("employee", convertToDTO(employee));
        model.addAttribute("employeeId", id);

        return "employees/form";
    }

    @PostMapping("/update/{id}")
    public String updateEmployee(
            @PathVariable Long id,
            @Valid @ModelAttribute("employee") EmployeeDTO employeeDTO,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("employeeId", id);
            return "employees/form";
        }

        try {
            Employee existingEmployee = employeeService.getEmployeeById(id)
                    .orElseThrow(() -> new NoSuchElementException(
                            "Employee not found."));

            Employee updatedEmployee = convertToEntity(employeeDTO);

            updatedEmployee.setActive(existingEmployee.getActive());

            employeeService.updateEmployee(id, updatedEmployee);

            return "redirect:/employees";

        } catch (IllegalArgumentException exception) {

            result.reject("employee.error", exception.getMessage());
            model.addAttribute("employeeId", id);

            return "employees/form";
        }
    }

    @PostMapping("/deactivate/{id}")
    public String deactivateEmployee(@PathVariable Long id) {

        employeeService.deactivateEmployee(id);

        return "redirect:/employees";
    }

    @GetMapping("/search")
    public String searchEmployees(
            @RequestParam String name,
            Model model) {

        model.addAttribute("employees",
                employeeService.searchEmployeesByName(name));

        return "employees/list";
    }

    @GetMapping("/{id}/account")
    public String showAccountForm(
            @PathVariable Long id,
            Model model) {

        Employee employee = employeeService.getEmployeeById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Employee not found."));

        model.addAttribute("employee", employee);
        model.addAttribute("account", new EmployeeAccountDTO());

        return "employees/account-form";
    }

    @PostMapping("/{id}/account")
    public String createEmployeeAccount(
            @PathVariable Long id,
            @Valid @ModelAttribute("account") EmployeeAccountDTO accountDTO,
            BindingResult result,
            Model model) {

        Employee employee = employeeService.getEmployeeById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Employee not found."));

        if (result.hasErrors()) {
            model.addAttribute("employee", employee);
            return "employees/account-form";
        }

        try {
            userAccountService.createEmployeeAccount(
                    id,
                    accountDTO.getUsername(),
                    accountDTO.getPassword()
            );

            return "redirect:/employees";

        } catch (IllegalArgumentException exception) {

            result.reject("account.error", exception.getMessage());
            model.addAttribute("employee", employee);

            return "employees/account-form";
        }
    }

    private Employee convertToEntity(EmployeeDTO dto) {

        Employee employee = new Employee();

        employee.setEmployeeCode(dto.getEmployeeCode());
        employee.setFullName(dto.getFullName());
        employee.setEmail(dto.getEmail());
        employee.setDepartment(dto.getDepartment());
        employee.setJoiningDate(dto.getJoiningDate());
        employee.setMonthlySalary(dto.getMonthlySalary());
        employee.setActive(true);

        return employee;
    }

    private EmployeeDTO convertToDTO(Employee employee) {

        EmployeeDTO dto = new EmployeeDTO();

        dto.setEmployeeCode(employee.getEmployeeCode());
        dto.setFullName(employee.getFullName());
        dto.setEmail(employee.getEmail());
        dto.setDepartment(employee.getDepartment());
        dto.setJoiningDate(employee.getJoiningDate());
        dto.setMonthlySalary(employee.getMonthlySalary());

        return dto;
    }
}
