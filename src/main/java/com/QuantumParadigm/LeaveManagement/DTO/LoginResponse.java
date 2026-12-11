package com.QuantumParadigm.LeaveManagement.DTO;

import com.QuantumParadigm.LeaveManagement.Enums.Role;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private String employeeId;
    private String name;
    private String email;
    private Role role;
    private String message;
}