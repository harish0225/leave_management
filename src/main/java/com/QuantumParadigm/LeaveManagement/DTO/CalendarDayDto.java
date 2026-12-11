package com.QuantumParadigm.LeaveManagement.DTO;

import java.time.LocalDate;
import java.util.List;
 
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
 
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class CalendarDayDto {
    private LocalDate date;
    private String dayOfWeek;          // MONDAY, TUESDAY...
    private boolean isHoliday;
    private String holidayName;        // null if not a holiday
    private List<CalendarLeaveEntryDto> employeesOnLeave;
}
