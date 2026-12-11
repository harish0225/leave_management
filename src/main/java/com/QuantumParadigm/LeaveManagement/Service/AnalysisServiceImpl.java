package com.QuantumParadigm.LeaveManagement.Service;




import java.time.LocalDate;
import java.util.StringJoiner;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.QuantumParadigm.LeaveManagement.Entity.Employee;
import com.QuantumParadigm.LeaveManagement.Entity.LeaveRequest;
import com.QuantumParadigm.LeaveManagement.Repository.AttendenceRepository;
import com.QuantumParadigm.LeaveManagement.Repository.LeaveRequestRepository;
import com.QuantumParadigm.LeaveManagement.Service.AnalysisService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * AnalysisServiceImpl
 *
 * Called automatically inside LeaveServiceImpl.applyLeave()
 * before the leave request is saved.
 *
 * Produces:
 *   - analysisNotes  → human-readable bullet points (stored in DB, shown in HR email)
 *   - riskScore      → LOW | MEDIUM | HIGH (shown as colour badge in HR email)
 *
 * Risk point system:
 *   Monthly quota exceeded   → +3 points
 *   High absences (>5/30d)   → +2 points
 *   Frequent leave history   → +1 point
 *   Duration > 1 day         → +2 points
 *   ─────────────────────────────────────
 *   0-1  points  → LOW
 *   2-4  points  → MEDIUM
 *   5+   points  → HIGH
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AnalysisServiceImpl implements AnalysisService {

    private final LeaveRequestRepository leaveRequestRepo;
    private final AttendenceRepository   attendenceRepo;

    // ─────────────────────────────────────────────────────────────────────
    // MAIN METHOD
    // ─────────────────────────────────────────────────────────────────────
    @Override
    @Transactional(readOnly = true)
    public LeaveRequest performAnalysis(LeaveRequest lr, Employee employee, boolean isNationalHoliday) {

        log.info("Running analysis for employee: {} | dates: {} to {}",
                employee.getEmployeeId(), lr.getFromDate(), lr.getToDate());

        StringJoiner notes = new StringJoiner(" | ");
        int riskPoints = 0;

        // ── 1. LEAVE BALANCE ANALYSIS ─────────────────────────────────────
        int month = lr.getFromDate().getMonthValue();
        int year  = lr.getFromDate().getYear();
        int quota = employee.getMonthlyLeaveQuota() != null ? employee.getMonthlyLeaveQuota() : 1;
        long usedThisMonth = leaveRequestRepo.countApprovedLeavesInMonth(employee, month, year);

        if (usedThisMonth >= quota) {
            notes.add("⚠️ Leave Balance: Monthly quota exceeded ("
                    + usedThisMonth + "/" + quota + " used this month)");
            riskPoints += 3;
        } else {
            notes.add("✅ Leave Balance: OK ("
                    + usedThisMonth + "/" + quota + " used this month)");
        }

        // ── 2. ATTENDANCE ANALYSIS (last 30 days) ─────────────────────────
        LocalDate thirtyDaysAgo = LocalDate.now().minusDays(30);
        long absentDays = attendenceRepo
                .findByEmployeeAndDateBetween(employee, thirtyDaysAgo, LocalDate.now())
                .stream()
                .filter(a -> "ABSENT".equals(a.getStatus()) || "ON_LEAVE".equals(a.getStatus()))
                .count();

        if (absentDays > 5) {
            notes.add("⚠️ Attendance: High absences in last 30 days — "
                    + absentDays + " days");
            riskPoints += 2;
        } else {
            notes.add("✅ Attendance: Normal pattern ("
                    + absentDays + " absences in last 30 days)");
        }

        // ── 3. LEAVE PATTERN ANALYSIS (overall history) ───────────────────
        long totalApprovedEver = leaveRequestRepo.findByEmployee(employee)
                .stream()
                .filter(l -> l.getStatus().name().contains("APPROVED"))
                .count();

        if (totalApprovedEver > 10) {
            notes.add("⚠️ Leave Pattern: Frequent leave history — "
                    + totalApprovedEver + " approved leaves total");
            riskPoints += 1;
        } else {
            notes.add("✅ Leave Pattern: Normal ("
                    + totalApprovedEver + " approved leaves total)");
        }

        // ── 4. POLICY VALIDATION ──────────────────────────────────────────
        if (isNationalHoliday) {
            notes.add("ℹ️ Policy: Requested date is a National Holiday — quota not consumed");
        } else if (lr.getNumberOfDays() > 1) {
            notes.add("⚠️ Policy: Requesting " + lr.getNumberOfDays()
                    + " days — company policy allows max 1 leave day per month");
            riskPoints += 2;
        } else {
            notes.add("✅ Policy: Duration within allowed limit (1 day)");
        }

        // ── 5. RISK SCORE GENERATION ──────────────────────────────────────
        LeaveRequest.RiskScore riskScore;
        if (riskPoints >= 5) {
            riskScore = LeaveRequest.RiskScore.HIGH;
        } else if (riskPoints >= 2) {
            riskScore = LeaveRequest.RiskScore.MEDIUM;
        } else {
            riskScore = LeaveRequest.RiskScore.LOW;
        }

        lr.setRiskScore(riskScore);
        lr.setAnalysisNotes(notes.toString());

        log.info("Analysis complete → Risk: {} | Notes: {}", riskScore, notes);
        return lr;
    }

    // ─────────────────────────────────────────────────────────────────────
    // HELPER: quick quota check (used in pre-validation)
    // ─────────────────────────────────────────────────────────────────────
    @Override
    @Transactional(readOnly = true)
    public boolean hasMonthlyQuota(Employee employee, int month, int year) {
        int quota = employee.getMonthlyLeaveQuota() != null ? employee.getMonthlyLeaveQuota() : 1;
        long used = leaveRequestRepo.countApprovedLeavesInMonth(employee, month, year);
        return used < quota;
    }
}