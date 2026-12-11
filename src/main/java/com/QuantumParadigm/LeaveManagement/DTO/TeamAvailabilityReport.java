package com.QuantumParadigm.LeaveManagement.DTO;

import java.util.List;

import com.QuantumParadigm.LeaveManagement.Enums.Department;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Full availability snapshot of a team for a specific date range.
 * Embedded inside LeaveResponse so HR sees it when viewing a leave request.
 */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class TeamAvailabilityReport {
    private Department teamDepartment;
    private String teamName;          // "IT Team", "Design Team", etc.
    private int totalMembers;
    private int availableCount;
    private int onLeaveCount;
    private double availabilityPercentage;
    private String teamRisk;          // LOW | MEDIUM | HIGH
    private String summary;           // one-line narrative for email
    private List<TeamMemberAvailabilityDto> members;
}
