package com.QuantumParadigm.LeaveManagement.DTO;

import com.QuantumParadigm.LeaveManagement.Enums.Department;
import com.QuantumParadigm.LeaveManagement.Enums.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EmployeeRegisterationRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotBlank(message = "Password is required")
    private String password;

    @NotBlank(message = "Employee ID is required")
    private String employeeId;

    /**
     * NEW — Which team this employee belongs to.
     * Values: IT_TEAM | DESIGN_TEAM | PRODUCTION_TEAM |
     *         SALES_MARKETING_TEAM | HR_TEAM | ACCOUNTS_TEAM | ADMINISTRATION
     * HR/Admin users use ADMINISTRATION.
     */
    @NotNull(message = "teamDepartment is required")
    private Department teamDepartment;

    private String designation;
    private String phone;

    @NotNull(message = "Role is required")
    private Role role;
}
