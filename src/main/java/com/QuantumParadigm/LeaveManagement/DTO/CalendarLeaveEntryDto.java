package com.QuantumParadigm.LeaveManagement.DTO;



import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CalendarLeaveEntryDto {
    private String employeeId;
    private String employeeName;
    private String designation;
    private String leaveType;
    private String status;       // PENDING, HR_APPROVED, ADMIN_APPROVED
}