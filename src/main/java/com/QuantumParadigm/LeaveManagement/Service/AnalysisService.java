package com.QuantumParadigm.LeaveManagement.Service;

import java.time.LocalDate;

import com.QuantumParadigm.LeaveManagement.Entity.Employee;
import com.QuantumParadigm.LeaveManagement.Entity.LeaveRequest;



import com.QuantumParadigm.LeaveManagement.Entity.Employee;
import com.QuantumParadigm.LeaveManagement.Entity.LeaveRequest;

/**
 * AnalysisService — runs automatically when an employee applies for leave.
 *
 * Checks performed (as per system design):
 *  1. Leave Balance Analysis     — how many leaves used this month vs quota
 *  2. Attendance Analysis        — absence pattern in last 30 days
 *  3. Leave Pattern Analysis     — total approved leaves history
 *  4. Policy Validation          — max 1 leave per month, duration check
 *  5. Risk Score Generation      — LOW / MEDIUM / HIGH
 *
 * NOT included (removed as per requirement):
 *  - Project Impact Analysis
 *  - Team Availability Analysis (handled separately by TeamAvailabilityService)
 */
public interface AnalysisService {

    /**
     * Runs all analysis checks on the leave request.
     * Sets riskScore and analysisNotes on the LeaveRequest object.
     * Returns the updated LeaveRequest.
     */
    LeaveRequest performAnalysis(LeaveRequest leaveRequest, Employee employee, boolean isNationalHoliday);

    /**
     * Quick check — does this employee have quota left for the given month?
     * Used as a pre-validation before saving the leave request.
     */
    boolean hasMonthlyQuota(Employee employee, int month, int year);
}