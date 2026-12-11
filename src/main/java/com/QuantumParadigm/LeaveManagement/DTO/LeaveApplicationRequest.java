package com.QuantumParadigm.LeaveManagement.DTO;

import java.time.LocalDate;

import com.QuantumParadigm.LeaveManagement.Enums.LeaveType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LeaveApplicationRequest {
 
    @NotNull(message = "Leave type is required")
    private LeaveType leaveType;
 
    @NotNull(message = "From date is required")
    private LocalDate fromDate;
 
    @NotNull(message = "To date is required")
    private LocalDate toDate;
 
    @NotBlank(message = "Reason is required")
    private String reason;

}
