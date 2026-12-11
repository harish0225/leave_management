package com.QuantumParadigm.LeaveManagement.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Status of one team member during the requested leave dates.
 * Shown inside TeamAvailabilityReport → shown to HR in email and API response.
 */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TeamMemberAvailabilityDto {
    private String employeeId;
    private String name;
    private String designation;
    private String email;
    // AVAILABLE | ON_LEAVE | ON_HOLIDAY
    private String availabilityStatus;
    // Only filled when ON_LEAVE
    private String conflictingLeaveDates;
    private String conflictingLeaveType;
}
