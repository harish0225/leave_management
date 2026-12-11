package com.QuantumParadigm.LeaveManagement.Service;

import java.time.LocalDate;

import com.QuantumParadigm.LeaveManagement.DTO.TeamAvailabilityReport;
import com.QuantumParadigm.LeaveManagement.Entity.Employee;
import com.QuantumParadigm.LeaveManagement.Enums.Department;

public interface TeamAvailabilityService {
    /**
     * Returns full availability report for the team on the given date range.
     * The applicant's own record is excluded (they can't check themselves).
     */
    TeamAvailabilityReport getTeamAvailability(
            Department dept, LocalDate from, LocalDate to, String applicantEmployeeId);

    /** Called after /api/auth/register — mirrors the employee into their team DB. */
    void syncEmployeeToTeamDb(Employee employee);

    /** Called when admin deactivates an employee. */
    void deactivateInTeamDb(String employeeId, Department dept);
}
