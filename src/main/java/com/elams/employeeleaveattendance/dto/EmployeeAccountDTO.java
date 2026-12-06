
package com.elams.employeeleaveattendance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class EmployeeAccountDTO {

    @NotBlank(message = "Username is required.")
    @Size(min = 4, max = 100,
            message = "Username must contain between 4 and 100 characters.")
    private String username;

    @NotBlank(message = "Password is required.")
    @Size(min = 8, max = 100,
            message = "Password must contain at least 8 characters.")
    private String password;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
