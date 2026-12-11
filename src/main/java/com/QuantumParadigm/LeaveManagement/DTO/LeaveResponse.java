package com.QuantumParadigm.LeaveManagement.DTO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import com.QuantumParadigm.LeaveManagement.Entity.LeaveRequest;
import com.QuantumParadigm.LeaveManagement.Enums.LeaveStatus;
import com.QuantumParadigm.LeaveManagement.Enums.LeaveType;
import lombok.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class LeaveResponse {
    private Long id;
    private Long employeeId;
    private String employeeName;
    private String employeeEmail;
    private String employeeIdStr;
    private String department;
    private LeaveType leaveType;
    private LocalDate fromDate;
    private LocalDate toDate;
    private Integer numberOfDays;
    private String reason;
    private LeaveStatus status;
    private String hrComments;
    private String hrActionBy;
    private LocalDateTime hrActionAt;
    private String adminComments;
    private String adminActionBy;
    private LocalDateTime adminActionAt;
    private LeaveRequest.RiskScore riskScore;
    private String analysisNotes;
    private Boolean isNationalHoliday;
    private LocalDateTime createdAt;

    /**
     * NEW — Team availability snapshot.
     * Populated when HR views a PENDING leave request.
     * Shows who in the applicant's team is ON_LEAVE / AVAILABLE
     * for the same date range.
     */
    private TeamAvailabilityReport teamAvailabilityReport;
}
