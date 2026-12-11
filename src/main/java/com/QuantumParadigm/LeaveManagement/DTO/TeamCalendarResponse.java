package com.QuantumParadigm.LeaveManagement.DTO;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
 
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class TeamCalendarResponse {
    private String department;   // e.g. IT_TEAM, or "ALL" for company-wide
    private int month;
    private int year;
    private List<CalendarDayDto> days;
}
 
