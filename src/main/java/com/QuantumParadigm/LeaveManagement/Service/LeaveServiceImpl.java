
//package com.QuantumParadigm.LeaveManagement.Service;
//
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.time.temporal.ChronoUnit;
//import java.util.List;
//import java.util.StringJoiner;
//import java.util.UUID;
//import java.util.stream.Collectors;
//
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import com.QuantumParadigm.LeaveManagement.DTO.AdminActionRequest;
//import com.QuantumParadigm.LeaveManagement.DTO.HrActionRequest;
//import com.QuantumParadigm.LeaveManagement.DTO.LeaveApplicationRequest;
//import com.QuantumParadigm.LeaveManagement.DTO.LeaveBalanceResponse;
//import com.QuantumParadigm.LeaveManagement.DTO.LeaveResponse;
//import com.QuantumParadigm.LeaveManagement.DTO.TeamAvailabilityReport;
//import com.QuantumParadigm.LeaveManagement.Entity.Attendence;
//import com.QuantumParadigm.LeaveManagement.Entity.Employee;
//import com.QuantumParadigm.LeaveManagement.Entity.LeaveBalance;
//import com.QuantumParadigm.LeaveManagement.Entity.LeaveRequest;
//import com.QuantumParadigm.LeaveManagement.Enums.Department;
//import com.QuantumParadigm.LeaveManagement.Enums.LeaveStatus;
//import com.QuantumParadigm.LeaveManagement.Enums.Role;
//import com.QuantumParadigm.LeaveManagement.ExceptionHandler.LeaveManagementException;
//import com.QuantumParadigm.LeaveManagement.Repository.AttendenceRepository;
//import com.QuantumParadigm.LeaveManagement.Repository.EmployeeRepository;
//import com.QuantumParadigm.LeaveManagement.Repository.LeaveBalanceRepository;
//import com.QuantumParadigm.LeaveManagement.Repository.LeaveRequestRepository;
//import com.QuantumParadigm.LeaveManagement.Repository.NationalHolidayRepository;
//
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//
//@Service @RequiredArgsConstructor @Slf4j @Transactional
//public class LeaveServiceImpl implements LeaveService {
//
//    private final LeaveRequestRepository  leaveRequestRepo;
//    private final LeaveBalanceRepository  leaveBalanceRepo;
//    private final AttendenceRepository    attendenceRepo;
//    private final EmployeeRepository      employeeRepo;
//    private final NationalHolidayRepository holidayRepo;
//    private final EmailService            emailService;
//    private final TeamAvailabilityService teamAvailabilityService;
//
//    // ──────────────────────────────────────────────────────────────────────
//    // EMPLOYEE: Apply for leave
//    // ──────────────────────────────────────────────────────────────────────
//    @Override
//    public LeaveResponse applyLeave(LeaveApplicationRequest req, Employee employee) {
//
//        if (req.getFromDate().isAfter(req.getToDate()))
//            throw new LeaveManagementException("From date cannot be after To date");
//        if (req.getFromDate().isBefore(LocalDate.now()))
//            throw new LeaveManagementException("Cannot apply for past dates");
//
//        // Check overlapping leaves
//        if (!leaveRequestRepo.findOverlappingLeaves(employee, req.getFromDate(), req.getToDate()).isEmpty())
//            throw new LeaveManagementException("You already have a leave for the same dates");
//
//        boolean isHoliday = holidayRepo.existsByDate(req.getFromDate());
//
//        // Monthly quota check (skip for national holidays)
//        if (!isHoliday) {
//            long used = leaveRequestRepo.countApprovedLeavesInMonth(
//                    employee, req.getFromDate().getMonthValue(), req.getFromDate().getYear());
////            if (used >= employee.getMonthlyLeaveQuota())
////                throw new LeaveManagementException("Monthly leave quota exhausted. Only 1 leave per month allowed.");
//        }
//
//        long days = ChronoUnit.DAYS.between(req.getFromDate(), req.getToDate()) + 1;
//
//        LeaveRequest lr = LeaveRequest.builder()
//                .employee(employee)
//                .leaveType(req.getLeaveType())			
//                .fromDate(req.getFromDate())
//                .toDate(req.getToDate())
//                .numberOfDays((int) days)
//                .reason(req.getReason())
//                .status(LeaveStatus.PENDING)
//                .isNationalHoliday(isHoliday)
//                .emailToken(UUID.randomUUID().toString())
//                .build();
//
//        // ── Analysis ──────────────────────────────────────────────────────
//        lr = performAnalysis(lr, employee, isHoliday);
//        lr = leaveRequestRepo.save(lr);
//
//        // ── Team availability for email (also returned in response) ───────
//        TeamAvailabilityReport teamReport = null;
//        if (employee.getTeamDepartment() != null && employee.getTeamDepartment() != Department.ADMINISTRATION) {
//            teamReport = teamAvailabilityService.getTeamAvailability(
//                    employee.getTeamDepartment(), req.getFromDate(), req.getToDate(), employee.getEmployeeId());
//        }
//
//        // ── Email HR ──────────────────────────────────────────────────────
//        final TeamAvailabilityReport finalReport = teamReport;
//        for (Employee hr : employeeRepo.findByRole(Role.HR))
//            emailService.sendLeaveRequestToHR(lr, hr, finalReport);
//
//        return mapToResponse(lr, teamReport);
//    }
//
//    // ──────────────────────────────────────────────────────────────────────
//    // HR Action via Postman
//    // ──────────────────────────────────────────────────────────────────────
//    @Override
//    public LeaveResponse hrAction(Long leaveId, HrActionRequest req, Employee hr) {
//        LeaveRequest lr = leaveRequestRepo.findById(leaveId)
//                .orElseThrow(() -> new LeaveManagementException("Leave not found: " + leaveId));
//        if (lr.getStatus() != LeaveStatus.PENDING)
//            throw new LeaveManagementException("Leave is not PENDING. Current: " + lr.getStatus());
//        return doHrAction(lr, req.getAction(), req.getComments(), hr.getName());
//    }
//
//    // ──────────────────────────────────────────────────────────────────────
//    // HR Action via email link (token-based, no auth header needed)
//    // ──────────────────────────────────────────────────────────────────────
//    @Override
//    public LeaveResponse hrActionByToken(String token, String action) {
//        LeaveRequest lr = leaveRequestRepo.findByEmailToken(token)
//                .orElseThrow(() -> new LeaveManagementException("Invalid or expired token"));
//        if (lr.getStatus() != LeaveStatus.PENDING)
//            throw new LeaveManagementException("This leave has already been actioned");
//        return doHrAction(lr, action, "Action taken via email link", "HR (Email)");
//    }
//
//    private LeaveResponse doHrAction(LeaveRequest lr, String action, String comments, String hrName) {
//        lr.setHrComments(comments);
//        lr.setHrActionBy(hrName);
//        lr.setHrActionAt(LocalDateTime.now());
//
//        if ("APPROVE".equalsIgnoreCase(action)) {
//            lr.setStatus(LeaveStatus.HR_APPROVED);
//            lr.setEmailToken(UUID.randomUUID().toString()); // fresh token for Admin email
//            lr = leaveRequestRepo.save(lr);
//            for (Employee admin : employeeRepo.findByRole(Role.ADMIN))
//                emailService.sendLeaveRequestToAdmin(lr, admin);
//        }
//        else {
//            lr.setStatus(LeaveStatus.HR_REJECTED);
//            lr = leaveRequestRepo.save(lr);
//            emailService.sendLeaveStatusToEmployee(lr);
//        }
//        return mapToResponse(lr, null);
//    }
//
//    // ──────────────────────────────────────────────────────────────────────
//    // Admin Action via Postman
//    // ──────────────────────────────────────────────────────────────────────
//    @Override
//    public LeaveResponse adminAction(Long leaveId, AdminActionRequest req, Employee admin) {
//        LeaveRequest lr = leaveRequestRepo.findById(leaveId)
//                .orElseThrow(() -> new LeaveManagementException("Leave not found: " + leaveId));
//        if (lr.getStatus() != LeaveStatus.HR_APPROVED)
//            throw new LeaveManagementException("Leave must be HR_APPROVED first. Current: " + lr.getStatus());
//        return doAdminAction(lr, req.getAction(), req.getComments(), admin.getName());
//    }
//
//    // ──────────────────────────────────────────────────────────────────────
//    // Admin Action via email link
//    // ──────────────────────────────────────────────────────────────────────
//    @Override
//    public LeaveResponse adminActionByToken(String token, String action) {
//        LeaveRequest lr = leaveRequestRepo.findByEmailToken(token)
//                .orElseThrow(() -> new LeaveManagementException("Invalid or expired token"));
//        if (lr.getStatus() != LeaveStatus.HR_APPROVED)
//            throw new LeaveManagementException("This leave has already been actioned by Admin");
//        return doAdminAction(lr, action, "Action taken via email link", "Admin (Email)");
//    }
//
//    private LeaveResponse doAdminAction(LeaveRequest lr, String action, String comments, String adminName) {
//        lr.setAdminComments(comments);
//        lr.setAdminActionBy(adminName);
//        lr.setAdminActionAt(LocalDateTime.now());
//
//        if ("APPROVE".equalsIgnoreCase(action)) {
//            lr.setStatus(LeaveStatus.ADMIN_APPROVED);
//            lr = leaveRequestRepo.save(lr);
//            updateLeaveBalance(lr);
//            markAttendance(lr);
//        } else {
//            lr.setStatus(LeaveStatus.ADMIN_REJECTED);
//            lr = leaveRequestRepo.save(lr);
//        }
//
//        emailService.sendLeaveStatusToEmployee(lr);
//        for (Employee hr : employeeRepo.findByRole(Role.HR))
//            emailService.sendAdminDecisionToHR(lr, hr);
//
//        return mapToResponse(lr, null);
//    }
//
//    // ──────────────────────────────────────────────────────────────────────
//    // Analysis Engine
//    // ──────────────────────────────────────────────────────────────────────
//    private LeaveRequest performAnalysis(LeaveRequest lr, Employee emp, boolean isHoliday) {
//        StringJoiner notes = new StringJoiner(" | ");
//        int risk = 0;
//
//        // 1. Monthly quota
//        long used = leaveRequestRepo.countApprovedLeavesInMonth(
//                emp, lr.getFromDate().getMonthValue(), lr.getFromDate().getYear());
//        int quota = emp.getMonthlyLeaveQuota() != null ? emp.getMonthlyLeaveQuota() : 1;
//        if (used >= quota) {notes.add("ℹ️ Leaves taken this month: " + used);}
//        else { notes.add("✅ Leave balance OK ("+used+"/"+quota+" used this month)"); }
//
//        // 2. Attendance pattern (last 30 days)
//        long absent = attendenceRepo.findByEmployeeAndDateBetween(
//                emp, LocalDate.now().minusDays(30), LocalDate.now()).stream()
//                .filter(a -> "ABSENT".equals(a.getStatus()) || "ON_LEAVE".equals(a.getStatus())).count();
//        if (absent > 5) { notes.add("⚠️ High absences last 30 days: "+absent); risk += 2; }
//        else { notes.add("✅ Attendance OK ("+absent+" absences in 30 days)"); }
//
//        // 3. Leave pattern
//        long totalApproved = leaveRequestRepo.findByEmployee(emp).stream()
//                .filter(l -> l.getStatus().name().contains("APPROVED")).count();
//        if (totalApproved > 10) { notes.add("⚠️ Frequent leave history: "+totalApproved+" total"); risk += 1; }
//
//        // 4. National holiday
//        if (isHoliday) notes.add("ℹ️ Requested date is a National Holiday");
//
//        // 5. Duration policy
////        if (lr.getNumberOfDays() > 1 && !isHoliday) {
////            notes.add("⚠️ Requesting "+lr.getNumberOfDays()+" days — policy: 1 per month"); risk += 2;
////        }
//        if (lr.getNumberOfDays() > 3)notes.add("ℹ️ Requesting " + lr.getNumberOfDays() + " days — HR/Admin discretion");
//
//        LeaveRequest.RiskScore riskScore = risk >= 5 ? LeaveRequest.RiskScore.HIGH
//                : risk >= 2 ? LeaveRequest.RiskScore.MEDIUM : LeaveRequest.RiskScore.LOW;
//        lr.setRiskScore(riskScore);
//        lr.setAnalysisNotes(notes.toString());
//        return lr;
//    }
//
//    
//    
//    // ──────────────────────────────────────────────────────────────────────
//    // Leave balance update after Admin approval
//    // ──────────────────────────────────────────────────────────────────────
//    private void updateLeaveBalance(LeaveRequest lr) {
//        int month = lr.getFromDate().getMonthValue(), year = lr.getFromDate().getYear();
//        LeaveBalance bal = leaveBalanceRepo.findByEmployee(lr.getEmployee())
//                .orElse(LeaveBalance.builder().employee(lr.getEmployee())
//                        .monthlyQuota(1).takenThisMonth(0).totalTakenThisYear(0)
//                        .holidaysAvailed(0).trackingMonth(month).trackingYear(year).build());
//        if (bal.getTrackingMonth() != null && (bal.getTrackingMonth() != month || bal.getTrackingYear() != year)) {
//            bal.setTakenThisMonth(0); bal.setTrackingMonth(month); bal.setTrackingYear(year);
//        }
//        if (Boolean.TRUE.equals(lr.getIsNationalHoliday()))
//            bal.setHolidaysAvailed(bal.getHolidaysAvailed() + lr.getNumberOfDays());
//        else {
//            bal.setTakenThisMonth(bal.getTakenThisMonth() + lr.getNumberOfDays());
//            bal.setTotalTakenThisYear(bal.getTotalTakenThisYear() + lr.getNumberOfDays());
//        }
//        leaveBalanceRepo.save(bal);
//    }
//
//    // ──────────────────────────────────────────────────────────────────────
//    // Mark attendance ON_LEAVE for each approved day
//    // ──────────────────────────────────────────────────────────────────────
//    private void markAttendance(LeaveRequest lr) {
//        LocalDate d = lr.getFromDate();
//        while (!d.isAfter(lr.getToDate())) {
//            final LocalDate cur = d;
//            Attendence att = attendenceRepo.findByEmployeeAndDate(lr.getEmployee(), cur)
//                    .orElse(Attendence.builder().employee(lr.getEmployee()).date(cur).build());
//            att.setStatus("ON_LEAVE");
//            att.setLeaveRequestId(lr.getId());
//            attendenceRepo.save(att);
//            d = d.plusDays(1);
//        }
//    }
//
//    // ──────────────────────────────────────────────────────────────────────
//    // Query methods
//    // ──────────────────────────────────────────────────────────────────────
//    @Override @Transactional(readOnly = true)
//    public List<LeaveResponse> getAllPendingRequests() {
//        return leaveRequestRepo.findAllPendingRequests().stream()
//                .map(lr -> {
//                    // Attach team availability report for HR to see
//                    TeamAvailabilityReport report = null;
//                    Employee emp = lr.getEmployee();
//                    if (emp.getTeamDepartment() != null && emp.getTeamDepartment() != Department.ADMINISTRATION) {
//                        report = teamAvailabilityService.getTeamAvailability(
//                                emp.getTeamDepartment(), lr.getFromDate(), lr.getToDate(), emp.getEmployeeId());
//                    }
//                    return mapToResponse(lr, report);
//                }).collect(Collectors.toList());
//    }
//
//    @Override @Transactional(readOnly = true)
//    public List<LeaveResponse> getAllHrApprovedRequests() {
//        return leaveRequestRepo.findAllHrApprovedRequests().stream()
//                .map(lr -> mapToResponse(lr, null)).collect(Collectors.toList());
//    }
//
//    @Override @Transactional(readOnly = true)
//    public List<LeaveResponse> getEmployeeLeaveHistory(Employee employee) {
//        return leaveRequestRepo.findByEmployeeOrderByCreatedAtDesc(employee).stream()
//                .map(lr -> mapToResponse(lr, null)).collect(Collectors.toList());
//    }
//
//    @Override @Transactional(readOnly = true)
//    public LeaveResponse getLeaveById(Long id) {
//        return leaveRequestRepo.findById(id).map(lr -> mapToResponse(lr, null))
//                .orElseThrow(() -> new LeaveManagementException("Leave not found: " + id));
//    }
//
//    @Override @Transactional(readOnly = true)
//    public LeaveBalanceResponse getLeaveBalance(Employee employee) {
//        LeaveBalance b = leaveBalanceRepo.findByEmployee(employee)
//                .orElse(LeaveBalance.builder().employee(employee).monthlyQuota(1)
//                        .takenThisMonth(0).totalTakenThisYear(0).holidaysAvailed(0)
//                        .trackingMonth(LocalDate.now().getMonthValue()).trackingYear(LocalDate.now().getYear()).build());
//        return LeaveBalanceResponse.builder()
//                .employeeId(employee.getId()).employeeName(employee.getName())
//                .employeeIdStr(employee.getEmployeeId())
//                .monthlyQuota(b.getMonthlyQuota()).takenThisMonth(b.getTakenThisMonth())
//                .remainingThisMonth(b.getMonthlyQuota() - b.getTakenThisMonth())
//                .totalTakenThisYear(b.getTotalTakenThisYear()).holidaysAvailed(b.getHolidaysAvailed())
//                .trackingMonth(b.getTrackingMonth()).trackingYear(b.getTrackingYear()).build();
//    }
//
//    @Override @Transactional(readOnly = true)
//    public List<LeaveResponse> getAllLeaves() {
//        return leaveRequestRepo.findAll().stream().map(lr -> mapToResponse(lr, null)).collect(Collectors.toList());
//    }
//
//    
//    
//    
//    // ──────────────────────────────────────────────────────────────────────
//    // Mapper
//    // ──────────────────────────────────────────────────────────────────────
//    private LeaveResponse mapToResponse(LeaveRequest lr, TeamAvailabilityReport report) {
//        return LeaveResponse.builder()
//                .id(lr.getId())
//                .employeeId(lr.getEmployee().getId())
//                .employeeName(lr.getEmployee().getName())
//                .employeeEmail(lr.getEmployee().getEmail())
//                .employeeIdStr(lr.getEmployee().getEmployeeId())
//                .department(lr.getEmployee().getDepartment())
//                .leaveType(lr.getLeaveType())
//                .fromDate(lr.getFromDate()).toDate(lr.getToDate())
//                .numberOfDays(lr.getNumberOfDays()).reason(lr.getReason())
//                .status(lr.getStatus())
//                .hrComments(lr.getHrComments()).hrActionBy(lr.getHrActionBy()).hrActionAt(lr.getHrActionAt())
//                .adminComments(lr.getAdminComments()).adminActionBy(lr.getAdminActionBy()).adminActionAt(lr.getAdminActionAt())
//                .riskScore(lr.getRiskScore()).analysisNotes(lr.getAnalysisNotes())
//                .isNationalHoliday(lr.getIsNationalHoliday()).createdAt(lr.getCreatedAt())
//                .teamAvailabilityReport(report)   // ← NEW
//                .build();
//    }
//}













//revet logic

//package com.QuantumParadigm.LeaveManagement.Service;
//
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.time.temporal.ChronoUnit;
//import java.util.List;
//import java.util.StringJoiner;
//import java.util.UUID;
//import java.util.stream.Collectors;
//
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import com.QuantumParadigm.LeaveManagement.DTO.AdminActionRequest;
//import com.QuantumParadigm.LeaveManagement.DTO.HrActionRequest;
//import com.QuantumParadigm.LeaveManagement.DTO.LeaveApplicationRequest;
//import com.QuantumParadigm.LeaveManagement.DTO.LeaveBalanceResponse;
//import com.QuantumParadigm.LeaveManagement.DTO.LeaveResponse;
//import com.QuantumParadigm.LeaveManagement.DTO.TeamAvailabilityReport;
//import com.QuantumParadigm.LeaveManagement.Entity.Attendence;
//import com.QuantumParadigm.LeaveManagement.Entity.Employee;
//import com.QuantumParadigm.LeaveManagement.Entity.LeaveBalance;
//import com.QuantumParadigm.LeaveManagement.Entity.LeaveRequest;
//import com.QuantumParadigm.LeaveManagement.Enums.Department;
//import com.QuantumParadigm.LeaveManagement.Enums.LeaveStatus;
//import com.QuantumParadigm.LeaveManagement.Enums.Role;
//import com.QuantumParadigm.LeaveManagement.ExceptionHandler.LeaveManagementException;
//import com.QuantumParadigm.LeaveManagement.Repository.AttendenceRepository;
//import com.QuantumParadigm.LeaveManagement.Repository.EmployeeRepository;
//import com.QuantumParadigm.LeaveManagement.Repository.LeaveBalanceRepository;
//import com.QuantumParadigm.LeaveManagement.Repository.LeaveRequestRepository;
//import com.QuantumParadigm.LeaveManagement.Repository.NationalHolidayRepository;
//
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//
//@Service @RequiredArgsConstructor @Slf4j @Transactional
//public class LeaveServiceImpl implements LeaveService {
//
//    private final LeaveRequestRepository  leaveRequestRepo;
//    private final LeaveBalanceRepository  leaveBalanceRepo;
//    private final AttendenceRepository    attendenceRepo;
//    private final EmployeeRepository      employeeRepo;
//    private final NationalHolidayRepository holidayRepo;
//    private final EmailService            emailService;
//    private final TeamAvailabilityService teamAvailabilityService;
//
//    // ──────────────────────────────────────────────────────────────────────
//    // EMPLOYEE: Apply for leave
//    // ──────────────────────────────────────────────────────────────────────
//    @Override
//    public LeaveResponse applyLeave(LeaveApplicationRequest req, Employee employee) {
//
//        if (req.getFromDate().isAfter(req.getToDate()))
//            throw new LeaveManagementException("From date cannot be after To date");
//        if (req.getFromDate().isBefore(LocalDate.now()))
//            throw new LeaveManagementException("Cannot apply for past dates");
//
//        // Check overlapping leaves
//        if (!leaveRequestRepo.findOverlappingLeaves(employee, req.getFromDate(), req.getToDate()).isEmpty())
//            throw new LeaveManagementException("You already have a leave for the same dates");
//
//        boolean isHoliday = holidayRepo.existsByDate(req.getFromDate());
//
//        // ✅ No hard monthly quota block — employees can apply any number of leaves.
//        // HR and Admin decide on approval. The analysis engine below still flags
//        // high-frequency usage as an informational note for HR/Admin to review.
//
//        long days = ChronoUnit.DAYS.between(req.getFromDate(), req.getToDate()) + 1;
//
//        LeaveRequest lr = LeaveRequest.builder()
//                .employee(employee)
//                .leaveType(req.getLeaveType())
//                .fromDate(req.getFromDate())
//                .toDate(req.getToDate())
//                .numberOfDays((int) days)
//                .reason(req.getReason())
//                .status(LeaveStatus.PENDING)
//                .isNationalHoliday(isHoliday)
//                .emailToken(UUID.randomUUID().toString())
//                .build();
//
//        // ── Analysis ──────────────────────────────────────────────────────
//        lr = performAnalysis(lr, employee, isHoliday);
//        lr = leaveRequestRepo.save(lr);
//
//        // ── Team availability for email (also returned in response) ───────
//        TeamAvailabilityReport teamReport = null;
//        if (employee.getTeamDepartment() != null && employee.getTeamDepartment() != Department.ADMINISTRATION) {
//            teamReport = teamAvailabilityService.getTeamAvailability(
//                    employee.getTeamDepartment(), req.getFromDate(), req.getToDate(), employee.getEmployeeId());
//        }
//
//        // ── Email HR ──────────────────────────────────────────────────────
//        final TeamAvailabilityReport finalReport = teamReport;
//        for (Employee hr : employeeRepo.findByRole(Role.HR))
//            emailService.sendLeaveRequestToHR(lr, hr, finalReport);
//
//        return mapToResponse(lr, teamReport);
//    }
//
//    // ──────────────────────────────────────────────────────────────────────
//    // HR Action via Postman
//    // ──────────────────────────────────────────────────────────────────────
//    @Override
//    public LeaveResponse hrAction(Long leaveId, HrActionRequest req, Employee hr) {
//        LeaveRequest lr = leaveRequestRepo.findById(leaveId)
//                .orElseThrow(() -> new LeaveManagementException("Leave not found: " + leaveId));
//        if (lr.getStatus() != LeaveStatus.PENDING)
//            throw new LeaveManagementException("Leave is not PENDING. Current: " + lr.getStatus());
//        return doHrAction(lr, req.getAction(), req.getComments(), hr.getName());
//    }
//
//    // ──────────────────────────────────────────────────────────────────────
//    // HR Action via email link (token-based, no auth header needed)
//    // ──────────────────────────────────────────────────────────────────────
//    @Override
//    public LeaveResponse hrActionByToken(String token, String action) {
//        LeaveRequest lr = leaveRequestRepo.findByEmailToken(token)
//                .orElseThrow(() -> new LeaveManagementException("Invalid or expired token"));
//        if (lr.getStatus() != LeaveStatus.PENDING)
//            throw new LeaveManagementException("This leave has already been actioned");
//        return doHrAction(lr, action, "Action taken via email link", "HR (Email)");
//    }
//
//    private LeaveResponse doHrAction(LeaveRequest lr, String action, String comments, String hrName) {
//        lr.setHrComments(comments);
//        lr.setHrActionBy(hrName);
//        lr.setHrActionAt(LocalDateTime.now());
//
//        if ("APPROVE".equalsIgnoreCase(action)) {
//            lr.setStatus(LeaveStatus.HR_APPROVED);
//            lr.setEmailToken(UUID.randomUUID().toString()); // fresh token for Admin email
//            lr = leaveRequestRepo.saveAndFlush(lr); // ✅ commit to DB before async email reads it
//            final LeaveRequest savedLr = lr;
//            try {
//                for (Employee admin : employeeRepo.findByRole(Role.ADMIN))
//                    emailService.sendLeaveRequestToAdmin(savedLr, admin);
//            } catch (Exception e) {
//                log.error("Email to admin failed but DB save succeeded. LeaveId={}", savedLr.getId(), e);
//            }
//        } else {
//            lr.setStatus(LeaveStatus.HR_REJECTED);
//            lr = leaveRequestRepo.saveAndFlush(lr); // ✅ commit to DB before async email reads it
//            final LeaveRequest savedLr = lr;
//            try {
//                // Notify employee about rejection
//                emailService.sendLeaveStatusToEmployee(savedLr);
//                // ✅ Also notify Admin with a REVERT option, so Admin can override HR if needed
//                for (Employee admin : employeeRepo.findByRole(Role.ADMIN))
//                    emailService.sendHrRejectionNotifyToAdmin(savedLr, admin);
//            } catch (Exception e) {
//                log.error("Email failed but DB save succeeded. LeaveId={}", savedLr.getId(), e);
//            }
//        }
//        return mapToResponse(lr, null);
//    }
//
//    // ──────────────────────────────────────────────────────────────────────
//    // Admin Action via Postman
//    // ──────────────────────────────────────────────────────────────────────
//    @Override
//    public LeaveResponse adminAction(Long leaveId, AdminActionRequest req, Employee admin) {
//        LeaveRequest lr = leaveRequestRepo.findById(leaveId)
//                .orElseThrow(() -> new LeaveManagementException("Leave not found: " + leaveId));
//        if (lr.getStatus() != LeaveStatus.HR_APPROVED)
//            throw new LeaveManagementException("Leave must be HR_APPROVED first. Current: " + lr.getStatus());
//        return doAdminAction(lr, req.getAction(), req.getComments(), admin.getName());
//    }
//
//    // ──────────────────────────────────────────────────────────────────────
//    // Admin Action via email link
//    // ──────────────────────────────────────────────────────────────────────
//    @Override
//    public LeaveResponse adminActionByToken(String token, String action) {
//        LeaveRequest lr = leaveRequestRepo.findByEmailToken(token)
//                .orElseThrow(() -> new LeaveManagementException("Invalid or expired token"));
//        if (lr.getStatus() != LeaveStatus.HR_APPROVED)
//            throw new LeaveManagementException("This leave has already been actioned by Admin");
//        return doAdminAction(lr, action, "Action taken via email link", "Admin (Email)");
//    }
//
//    private LeaveResponse doAdminAction(LeaveRequest lr, String action, String comments, String adminName) {
//        lr.setAdminComments(comments);
//        lr.setAdminActionBy(adminName);
//        lr.setAdminActionAt(LocalDateTime.now());
//
//        if ("APPROVE".equalsIgnoreCase(action)) {
//            lr.setStatus(LeaveStatus.ADMIN_APPROVED);
//            lr = leaveRequestRepo.saveAndFlush(lr); // ✅ commit before balance/attendance + email
//            updateLeaveBalance(lr);
//            markAttendance(lr);
//        } else {
//            lr.setStatus(LeaveStatus.ADMIN_REJECTED);
//            lr = leaveRequestRepo.saveAndFlush(lr);
//        }
//
//        final LeaveRequest savedLr = lr;
//        try {
//            emailService.sendLeaveStatusToEmployee(savedLr);
//            for (Employee hr : employeeRepo.findByRole(Role.HR))
//                emailService.sendAdminDecisionToHR(savedLr, hr);
//        } catch (Exception e) {
//            log.error("Email sending failed after admin action but DB save succeeded. LeaveId={}", savedLr.getId(), e);
//        }
//
//        return mapToResponse(lr, null);
//    }
//
//    // ──────────────────────────────────────────────────────────────────────
//    // Admin Reverts HR Rejection → back to PENDING, HR re-notified
//    // ──────────────────────────────────────────────────────────────────────
//    @Override
//    public LeaveResponse revertHrRejection(Long leaveId, String adminReason, Employee admin) {
//        LeaveRequest lr = leaveRequestRepo.findById(leaveId)
//                .orElseThrow(() -> new LeaveManagementException("Leave not found: " + leaveId));
//        if (lr.getStatus() != LeaveStatus.HR_REJECTED)
//            throw new LeaveManagementException("Can only revert HR_REJECTED leaves. Current: " + lr.getStatus());
//        return doRevert(lr, adminReason, admin.getName());
//    }
//
//    @Override
//    public LeaveResponse revertHrRejectionByToken(String token) {
//        LeaveRequest lr = leaveRequestRepo.findByEmailToken(token)
//                .orElseThrow(() -> new LeaveManagementException("Invalid or expired token"));
//        if (lr.getStatus() != LeaveStatus.HR_REJECTED)
//            throw new LeaveManagementException("Can only revert HR_REJECTED leaves. Current: " + lr.getStatus());
//        return doRevert(lr, "Admin instructed to reconsider via email", "Admin (Email)");
//    }
//
//    private LeaveResponse doRevert(LeaveRequest lr, String adminReason, String adminName) {
//        // Reset back to PENDING with a fresh token so HR gets a new email link
//        lr.setStatus(LeaveStatus.PENDING);
//        lr.setHrComments(null);
//        lr.setHrActionBy(null);
//        lr.setHrActionAt(null);
//        lr.setAdminComments("⚠️ Reverted by " + adminName + ": " + adminReason);
//        lr.setEmailToken(UUID.randomUUID().toString()); // fresh token for new HR email
//        lr = leaveRequestRepo.saveAndFlush(lr);
//
//        final LeaveRequest savedLr = lr;
//        try {
//            // Re-notify HR with a special revert email
//            for (Employee hr : employeeRepo.findByRole(Role.HR))
//                emailService.sendRevertNotificationToHR(savedLr, hr, adminReason);
//        } catch (Exception e) {
//            log.error("Revert email to HR failed but DB updated. LeaveId={}", savedLr.getId(), e);
//        }
//        return mapToResponse(lr, null);
//    }
//
//    // ──────────────────────────────────────────────────────────────────────
//    // Analysis Engine
//    // ──────────────────────────────────────────────────────────────────────
//    private LeaveRequest performAnalysis(LeaveRequest lr, Employee emp, boolean isHoliday) {
//        StringJoiner notes = new StringJoiner(" | ");
//        int risk = 0;
//
//        // 1. Monthly leave count (informational only — no hard block, HR/Admin decides)
//        long used = leaveRequestRepo.countApprovedLeavesInMonth(
//                emp, lr.getFromDate().getMonthValue(), lr.getFromDate().getYear());
//        int quota = emp.getMonthlyLeaveQuota() != null ? emp.getMonthlyLeaveQuota() : 1;
//        notes.add("ℹ️ Leaves taken this month: " + used);
//
//        // 2. Attendance pattern (last 30 days)
//        long absent = attendenceRepo.findByEmployeeAndDateBetween(
//                emp, LocalDate.now().minusDays(30), LocalDate.now()).stream()
//                .filter(a -> "ABSENT".equals(a.getStatus()) || "ON_LEAVE".equals(a.getStatus())).count();
//        if (absent > 5) { notes.add("⚠️ High absences last 30 days: "+absent); risk += 2; }
//        else { notes.add("✅ Attendance OK ("+absent+" absences in 30 days)"); }
//
//        // 3. Leave pattern
//        long totalApproved = leaveRequestRepo.findByEmployee(emp).stream()
//                .filter(l -> l.getStatus().name().contains("APPROVED")).count();
//        if (totalApproved > 10) { notes.add("⚠️ Frequent leave history: "+totalApproved+" total"); risk += 1; }
//
//        // 4. National holiday
//        if (isHoliday) notes.add("ℹ️ Requested date is a National Holiday");
//
//        // 5. Duration info (informational only)
//        if (lr.getNumberOfDays() > 3 && !isHoliday) {
//            notes.add("ℹ️ Requesting " + lr.getNumberOfDays() + " days — HR/Admin discretion applies");
//        }
//
//        LeaveRequest.RiskScore riskScore = risk >= 5 ? LeaveRequest.RiskScore.HIGH
//                : risk >= 2 ? LeaveRequest.RiskScore.MEDIUM : LeaveRequest.RiskScore.LOW;
//        lr.setRiskScore(riskScore);
//        lr.setAnalysisNotes(notes.toString());
//        return lr;
//    }
//
//    // ──────────────────────────────────────────────────────────────────────
//    // Leave balance update after Admin approval
//    // ──────────────────────────────────────────────────────────────────────
//    private void updateLeaveBalance(LeaveRequest lr) {
//        int month = lr.getFromDate().getMonthValue(), year = lr.getFromDate().getYear();
//        LeaveBalance bal = leaveBalanceRepo.findByEmployee(lr.getEmployee())
//                .orElse(LeaveBalance.builder().employee(lr.getEmployee())
//                        .monthlyQuota(1).takenThisMonth(0).totalTakenThisYear(0)
//                        .holidaysAvailed(0).trackingMonth(month).trackingYear(year).build());
//        if (bal.getTrackingMonth() != null && (bal.getTrackingMonth() != month || bal.getTrackingYear() != year)) {
//            bal.setTakenThisMonth(0); bal.setTrackingMonth(month); bal.setTrackingYear(year);
//        }
//        if (Boolean.TRUE.equals(lr.getIsNationalHoliday()))
//            bal.setHolidaysAvailed(bal.getHolidaysAvailed() + lr.getNumberOfDays());
//        else {
//            bal.setTakenThisMonth(bal.getTakenThisMonth() + lr.getNumberOfDays());
//            bal.setTotalTakenThisYear(bal.getTotalTakenThisYear() + lr.getNumberOfDays());
//        }
//        leaveBalanceRepo.save(bal);
//    }
//
//    // ──────────────────────────────────────────────────────────────────────
//    // Mark attendance ON_LEAVE for each approved day
//    // ──────────────────────────────────────────────────────────────────────
//    private void markAttendance(LeaveRequest lr) {
//        LocalDate d = lr.getFromDate();
//        while (!d.isAfter(lr.getToDate())) {
//            final LocalDate cur = d;
//            Attendence att = attendenceRepo.findByEmployeeAndDate(lr.getEmployee(), cur)
//                    .orElse(Attendence.builder().employee(lr.getEmployee()).date(cur).build());
//            att.setStatus("ON_LEAVE");
//            att.setLeaveRequestId(lr.getId());
//            attendenceRepo.save(att);
//            d = d.plusDays(1);
//        }
//    }
//
//    // ──────────────────────────────────────────────────────────────────────
//    // Query methods
//    // ──────────────────────────────────────────────────────────────────────
//    @Override @Transactional(readOnly = true)
//    public List<LeaveResponse> getAllPendingRequests() {
//        return leaveRequestRepo.findAllPendingRequests().stream()
//                .map(lr -> {
//                    // Attach team availability report for HR to see
//                    TeamAvailabilityReport report = null;
//                    Employee emp = lr.getEmployee();
//                    if (emp.getTeamDepartment() != null && emp.getTeamDepartment() != Department.ADMINISTRATION) {
//                        report = teamAvailabilityService.getTeamAvailability(
//                                emp.getTeamDepartment(), lr.getFromDate(), lr.getToDate(), emp.getEmployeeId());
//                    }
//                    return mapToResponse(lr, report);
//                }).collect(Collectors.toList());
//    }
//
//    @Override @Transactional(readOnly = true)
//    public List<LeaveResponse> getAllHrApprovedRequests() {
//        return leaveRequestRepo.findAllHrApprovedRequests().stream()
//                .map(lr -> mapToResponse(lr, null)).collect(Collectors.toList());
//    }
//
//    @Override @Transactional(readOnly = true)
//    public List<LeaveResponse> getEmployeeLeaveHistory(Employee employee) {
//        return leaveRequestRepo.findByEmployeeOrderByCreatedAtDesc(employee).stream()
//                .map(lr -> mapToResponse(lr, null)).collect(Collectors.toList());
//    }
//
//    @Override @Transactional(readOnly = true)
//    public LeaveResponse getLeaveById(Long id) {
//        return leaveRequestRepo.findById(id).map(lr -> mapToResponse(lr, null))
//                .orElseThrow(() -> new LeaveManagementException("Leave not found: " + id));
//    }
//
//    @Override @Transactional(readOnly = true)
//    public LeaveBalanceResponse getLeaveBalance(Employee employee) {
//        LeaveBalance b = leaveBalanceRepo.findByEmployee(employee)
//                .orElse(LeaveBalance.builder().employee(employee).monthlyQuota(1)
//                        .takenThisMonth(0).totalTakenThisYear(0).holidaysAvailed(0)
//                        .trackingMonth(LocalDate.now().getMonthValue()).trackingYear(LocalDate.now().getYear()).build());
//        return LeaveBalanceResponse.builder()
//                .employeeId(employee.getId()).employeeName(employee.getName())
//                .employeeIdStr(employee.getEmployeeId())
//                .monthlyQuota(b.getMonthlyQuota()).takenThisMonth(b.getTakenThisMonth())
//                .remainingThisMonth(b.getMonthlyQuota() - b.getTakenThisMonth())
//                .totalTakenThisYear(b.getTotalTakenThisYear()).holidaysAvailed(b.getHolidaysAvailed())
//                .trackingMonth(b.getTrackingMonth()).trackingYear(b.getTrackingYear()).build();
//    }
//
//    @Override @Transactional(readOnly = true)
//    public List<LeaveResponse> getAllLeaves() {
//        return leaveRequestRepo.findAll().stream().map(lr -> mapToResponse(lr, null)).collect(Collectors.toList());
//    }
//
//    // ──────────────────────────────────────────────────────────────────────
//    // Mapper
//    // ──────────────────────────────────────────────────────────────────────
//    private LeaveResponse mapToResponse(LeaveRequest lr, TeamAvailabilityReport report) {
//        return LeaveResponse.builder()
//                .id(lr.getId())
//                .employeeId(lr.getEmployee().getId())
//                .employeeName(lr.getEmployee().getName())
//                .employeeEmail(lr.getEmployee().getEmail())
//                .employeeIdStr(lr.getEmployee().getEmployeeId())
//                .department(lr.getEmployee().getDepartment())
//                .leaveType(lr.getLeaveType())
//                .fromDate(lr.getFromDate()).toDate(lr.getToDate())
//                .numberOfDays(lr.getNumberOfDays()).reason(lr.getReason())
//                .status(lr.getStatus())
//                .hrComments(lr.getHrComments()).hrActionBy(lr.getHrActionBy()).hrActionAt(lr.getHrActionAt())
//                .adminComments(lr.getAdminComments()).adminActionBy(lr.getAdminActionBy()).adminActionAt(lr.getAdminActionAt())
//                .riskScore(lr.getRiskScore()).analysisNotes(lr.getAnalysisNotes())
//                .isNationalHoliday(lr.getIsNationalHoliday()).createdAt(lr.getCreatedAt())
//                .teamAvailabilityReport(report)
//                .build();
//    }
//}























package com.QuantumParadigm.LeaveManagement.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.StringJoiner;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.QuantumParadigm.LeaveManagement.DTO.AdminActionRequest;
import com.QuantumParadigm.LeaveManagement.DTO.HrActionRequest;
import com.QuantumParadigm.LeaveManagement.DTO.LeaveApplicationRequest;
import com.QuantumParadigm.LeaveManagement.DTO.LeaveBalanceResponse;
import com.QuantumParadigm.LeaveManagement.DTO.LeaveResponse;
import com.QuantumParadigm.LeaveManagement.DTO.TeamAvailabilityReport;
import com.QuantumParadigm.LeaveManagement.Entity.Attendence;
import com.QuantumParadigm.LeaveManagement.Entity.Employee;
import com.QuantumParadigm.LeaveManagement.Entity.LeaveBalance;
import com.QuantumParadigm.LeaveManagement.Entity.LeaveRequest;
import com.QuantumParadigm.LeaveManagement.Enums.Department;
import com.QuantumParadigm.LeaveManagement.Enums.LeaveStatus;
import com.QuantumParadigm.LeaveManagement.Enums.Role;
import com.QuantumParadigm.LeaveManagement.ExceptionHandler.LeaveManagementException;
import com.QuantumParadigm.LeaveManagement.Repository.AttendenceRepository;
import com.QuantumParadigm.LeaveManagement.Repository.EmployeeRepository;
import com.QuantumParadigm.LeaveManagement.Repository.LeaveBalanceRepository;
import com.QuantumParadigm.LeaveManagement.Repository.LeaveRequestRepository;
import com.QuantumParadigm.LeaveManagement.Repository.NationalHolidayRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service @RequiredArgsConstructor @Slf4j @Transactional
public class LeaveServiceImpl implements LeaveService {

    private final LeaveRequestRepository  leaveRequestRepo;
    private final LeaveBalanceRepository  leaveBalanceRepo;
    private final AttendenceRepository    attendenceRepo;
    private final EmployeeRepository      employeeRepo;
    private final NationalHolidayRepository holidayRepo;
    private final EmailService            emailService;
    private final TeamAvailabilityService teamAvailabilityService;

    // ──────────────────────────────────────────────────────────────────────
    // EMPLOYEE: Apply for leave
    // ──────────────────────────────────────────────────────────────────────
    @Override
    public LeaveResponse applyLeave(LeaveApplicationRequest req, Employee employee) {

        if (req.getFromDate().isAfter(req.getToDate()))
            throw new LeaveManagementException("From date cannot be after To date");
        if (req.getFromDate().isBefore(LocalDate.now()))
            throw new LeaveManagementException("Cannot apply for past dates");

        // Check overlapping leaves
        if (!leaveRequestRepo.findOverlappingLeaves(employee, req.getFromDate(), req.getToDate()).isEmpty())
            throw new LeaveManagementException("You already have a leave for the same dates");

        boolean isHoliday = holidayRepo.existsByDate(req.getFromDate());

        // ✅ No hard monthly quota block — employees can apply any number of leaves.
        // HR and Admin decide on approval. The analysis engine below still flags
        // high-frequency usage as an informational note for HR/Admin to review.

        long days = ChronoUnit.DAYS.between(req.getFromDate(), req.getToDate()) + 1;

        LeaveRequest lr = LeaveRequest.builder()
                .employee(employee)
                .leaveType(req.getLeaveType())
                .fromDate(req.getFromDate())
                .toDate(req.getToDate())
                .numberOfDays((int) days)
                .reason(req.getReason())
                .status(LeaveStatus.PENDING)
                .isNationalHoliday(isHoliday)
                .emailToken(UUID.randomUUID().toString())
                .build();

        // ── Analysis ──────────────────────────────────────────────────────
        lr = performAnalysis(lr, employee, isHoliday);
        lr = leaveRequestRepo.save(lr);

        // ── Team availability for email (also returned in response) ───────
        TeamAvailabilityReport teamReport = null;
        if (employee.getTeamDepartment() != null && employee.getTeamDepartment() != Department.ADMINISTRATION) {
            teamReport = teamAvailabilityService.getTeamAvailability(
                    employee.getTeamDepartment(), req.getFromDate(), req.getToDate(), employee.getEmployeeId());
        }

        // ── Email HR ──────────────────────────────────────────────────────
        final TeamAvailabilityReport finalReport = teamReport;
        for (Employee hr : employeeRepo.findByRole(Role.HR))
            emailService.sendLeaveRequestToHR(lr, hr, finalReport);

        return mapToResponse(lr, teamReport);
    }

    // ──────────────────────────────────────────────────────────────────────
    // HR Action via Postman
    // ──────────────────────────────────────────────────────────────────────
    @Override
    public LeaveResponse hrAction(Long leaveId, HrActionRequest req, Employee hr) {
        LeaveRequest lr = leaveRequestRepo.findById(leaveId)
                .orElseThrow(() -> new LeaveManagementException("Leave not found: " + leaveId));
        if (lr.getStatus() != LeaveStatus.PENDING)
            throw new LeaveManagementException("Leave is not PENDING. Current: " + lr.getStatus());
        return doHrAction(lr, req.getAction(), req.getComments(), hr.getName());
    }

    // ──────────────────────────────────────────────────────────────────────
    // HR Action via email link (token-based, no auth header needed)
    // ──────────────────────────────────────────────────────────────────────
    @Override
    public LeaveResponse hrActionByToken(String token, String action) {
        LeaveRequest lr = leaveRequestRepo.findByEmailToken(token)
                .orElseThrow(() -> new LeaveManagementException("Invalid or expired token"));
        if (lr.getStatus() != LeaveStatus.PENDING)
            throw new LeaveManagementException("This leave has already been actioned");
        return doHrAction(lr, action, "Action taken via email link", "HR (Email)");
    }

    private LeaveResponse doHrAction(LeaveRequest lr, String action, String comments, String hrName) {
        lr.setHrComments(comments);
        lr.setHrActionBy(hrName);
        lr.setHrActionAt(LocalDateTime.now());

        if ("APPROVE".equalsIgnoreCase(action)) {
            lr.setStatus(LeaveStatus.HR_APPROVED);
            lr.setEmailToken(UUID.randomUUID().toString()); // fresh token for Admin email
            lr = leaveRequestRepo.saveAndFlush(lr); // ✅ commit to DB before async email reads it
            final LeaveRequest savedLr = lr;
            try {
                for (Employee admin : employeeRepo.findByRole(Role.ADMIN))
                    emailService.sendLeaveRequestToAdmin(savedLr, admin);
            } catch (Exception e) {
                log.error("Email to admin failed but DB save succeeded. LeaveId={}", savedLr.getId(), e);
            }
        } else {
            lr.setStatus(LeaveStatus.HR_REJECTED);
            lr = leaveRequestRepo.saveAndFlush(lr); // ✅ commit to DB before async email reads it
            final LeaveRequest savedLr = lr;
            try {
                // Notify employee about rejection
                emailService.sendLeaveStatusToEmployee(savedLr);
                // ✅ Also notify Admin with a REVERT option, so Admin can override HR if needed
                for (Employee admin : employeeRepo.findByRole(Role.ADMIN))
                    emailService.sendHrRejectionNotifyToAdmin(savedLr, admin);
            } catch (Exception e) {
                log.error("Email failed but DB save succeeded. LeaveId={}", savedLr.getId(), e);
            }
        }
        return mapToResponse(lr, null);
    }

    // ──────────────────────────────────────────────────────────────────────
    // Admin Action via Postman
    // ──────────────────────────────────────────────────────────────────────
    @Override
    public LeaveResponse adminAction(Long leaveId, AdminActionRequest req, Employee admin) {
        LeaveRequest lr = leaveRequestRepo.findById(leaveId)
                .orElseThrow(() -> new LeaveManagementException("Leave not found: " + leaveId));
        if (lr.getStatus() != LeaveStatus.HR_APPROVED)
            throw new LeaveManagementException("Leave must be HR_APPROVED first. Current: " + lr.getStatus());
        return doAdminAction(lr, req.getAction(), req.getComments(), admin.getName());
    }

    // ──────────────────────────────────────────────────────────────────────
    // Admin Action via email link
    // ──────────────────────────────────────────────────────────────────────
    @Override
    public LeaveResponse adminActionByToken(String token, String action) {
        LeaveRequest lr = leaveRequestRepo.findByEmailToken(token)
                .orElseThrow(() -> new LeaveManagementException("Invalid or expired token"));
        if (lr.getStatus() != LeaveStatus.HR_APPROVED)
            throw new LeaveManagementException("This leave has already been actioned by Admin");
        return doAdminAction(lr, action, "Action taken via email link", "Admin (Email)");
    }

    private LeaveResponse doAdminAction(LeaveRequest lr, String action, String comments, String adminName) {
        lr.setAdminComments(comments);
        lr.setAdminActionBy(adminName);
        lr.setAdminActionAt(LocalDateTime.now());

        if ("APPROVE".equalsIgnoreCase(action)) {
            lr.setStatus(LeaveStatus.ADMIN_APPROVED);
            lr = leaveRequestRepo.saveAndFlush(lr); // ✅ commit before balance/attendance + email
            updateLeaveBalance(lr);
            markAttendance(lr);
        } else {
            lr.setStatus(LeaveStatus.ADMIN_REJECTED);
            lr = leaveRequestRepo.saveAndFlush(lr);
        }

        final LeaveRequest savedLr = lr;
        try {
            emailService.sendLeaveStatusToEmployee(savedLr);
            for (Employee hr : employeeRepo.findByRole(Role.HR))
                emailService.sendAdminDecisionToHR(savedLr, hr);
        } catch (Exception e) {
            log.error("Email sending failed after admin action but DB save succeeded. LeaveId={}", savedLr.getId(), e);
        }

        return mapToResponse(lr, null);
    }

    // ──────────────────────────────────────────────────────────────────────
    // Admin Reverts HR Rejection → back to PENDING, HR re-notified
    // ──────────────────────────────────────────────────────────────────────
    @Override
    public LeaveResponse revertHrRejection(Long leaveId, String adminReason, Employee admin) {
        LeaveRequest lr = leaveRequestRepo.findById(leaveId)
                .orElseThrow(() -> new LeaveManagementException("Leave not found: " + leaveId));
        if (lr.getStatus() != LeaveStatus.HR_REJECTED)
            throw new LeaveManagementException("Can only revert HR_REJECTED leaves. Current: " + lr.getStatus());
        return doRevert(lr, adminReason, admin.getName());
    }

    @Override
    public LeaveResponse revertHrRejectionByToken(String token) {
        LeaveRequest lr = leaveRequestRepo.findByEmailToken(token)
                .orElseThrow(() -> new LeaveManagementException("Invalid or expired token"));
        if (lr.getStatus() != LeaveStatus.HR_REJECTED)
            throw new LeaveManagementException("Can only revert HR_REJECTED leaves. Current: " + lr.getStatus());
        return doRevert(lr, "Admin instructed to reconsider via email", "Admin (Email)");
    }

    private LeaveResponse doRevert(LeaveRequest lr, String adminReason, String adminName) {
        // Reset back to PENDING with a fresh token so HR gets a new email link
        lr.setStatus(LeaveStatus.PENDING);
        lr.setHrComments(null);
        lr.setHrActionBy(null);
        lr.setHrActionAt(null);
        lr.setAdminComments("⚠️ Reverted by " + adminName + ": " + adminReason);
        lr.setEmailToken(UUID.randomUUID().toString()); // fresh token for new HR email
        lr = leaveRequestRepo.saveAndFlush(lr);

        final LeaveRequest savedLr = lr;
        try {
            // Re-notify HR with a special revert email
            for (Employee hr : employeeRepo.findByRole(Role.HR))
                emailService.sendRevertNotificationToHR(savedLr, hr, adminReason);
        } catch (Exception e) {
            log.error("Revert email to HR failed but DB updated. LeaveId={}", savedLr.getId(), e);
        }
        return mapToResponse(lr, null);
    }

    // ──────────────────────────────────────────────────────────────────────
    // Analysis Engine
    // ──────────────────────────────────────────────────────────────────────
    private LeaveRequest performAnalysis(LeaveRequest lr, Employee emp, boolean isHoliday) {
        StringJoiner notes = new StringJoiner(" | ");
        int risk = 0;

        // 1. Monthly leave count (informational only — no hard block, HR/Admin decides)
        long used = leaveRequestRepo.countApprovedLeavesInMonth(
                emp, lr.getFromDate().getMonthValue(), lr.getFromDate().getYear());
        int quota = emp.getMonthlyLeaveQuota() != null ? emp.getMonthlyLeaveQuota() : 1;
        notes.add("ℹ️ Leaves taken this month: " + used);

        // 2. Attendance pattern (last 30 days)
        long absent = attendenceRepo.findByEmployeeAndDateBetween(
                emp, LocalDate.now().minusDays(30), LocalDate.now()).stream()
                .filter(a -> "ABSENT".equals(a.getStatus()) || "ON_LEAVE".equals(a.getStatus())).count();
        if (absent > 5) { notes.add("⚠️ High absences last 30 days: "+absent); risk += 2; }
        else { notes.add("✅ Attendance OK ("+absent+" absences in 30 days)"); }

        // 3. Leave pattern
        long totalApproved = leaveRequestRepo.findByEmployee(emp).stream()
                .filter(l -> l.getStatus().name().contains("APPROVED")).count();
        if (totalApproved > 10) { notes.add("⚠️ Frequent leave history: "+totalApproved+" total"); risk += 1; }

        // 4. National holiday
        if (isHoliday) notes.add("ℹ️ Requested date is a National Holiday");

        // 5. Duration info (informational only)
        if (lr.getNumberOfDays() > 3 && !isHoliday) {
            notes.add("ℹ️ Requesting " + lr.getNumberOfDays() + " days — HR/Admin discretion applies");
        }

        LeaveRequest.RiskScore riskScore = risk >= 5 ? LeaveRequest.RiskScore.HIGH
                : risk >= 2 ? LeaveRequest.RiskScore.MEDIUM : LeaveRequest.RiskScore.LOW;
        lr.setRiskScore(riskScore);
        lr.setAnalysisNotes(notes.toString());
        return lr;
    }

    // ──────────────────────────────────────────────────────────────────────
    // Leave balance update after Admin approval
    // ──────────────────────────────────────────────────────────────────────
    private void updateLeaveBalance(LeaveRequest lr) {
        int month = lr.getFromDate().getMonthValue(), year = lr.getFromDate().getYear();
        LeaveBalance bal = leaveBalanceRepo.findByEmployee(lr.getEmployee())
                .orElse(LeaveBalance.builder().employee(lr.getEmployee())
                        .monthlyQuota(1).takenThisMonth(0).totalTakenThisYear(0)
                        .holidaysAvailed(0).trackingMonth(month).trackingYear(year).build());
        if (bal.getTrackingMonth() != null && (bal.getTrackingMonth() != month || bal.getTrackingYear() != year)) {
            bal.setTakenThisMonth(0); bal.setTrackingMonth(month); bal.setTrackingYear(year);
        }
        if (Boolean.TRUE.equals(lr.getIsNationalHoliday()))
            bal.setHolidaysAvailed(bal.getHolidaysAvailed() + lr.getNumberOfDays());
        else {
            bal.setTakenThisMonth(bal.getTakenThisMonth() + lr.getNumberOfDays());
            bal.setTotalTakenThisYear(bal.getTotalTakenThisYear() + lr.getNumberOfDays());
        }
        leaveBalanceRepo.save(bal);
    }

    // ──────────────────────────────────────────────────────────────────────
    // Mark attendance ON_LEAVE for each approved day
    // ──────────────────────────────────────────────────────────────────────
    private void markAttendance(LeaveRequest lr) {
        LocalDate d = lr.getFromDate();
        while (!d.isAfter(lr.getToDate())) {
            final LocalDate cur = d;
            Attendence att = attendenceRepo.findByEmployeeAndDate(lr.getEmployee(), cur)
                    .orElse(Attendence.builder().employee(lr.getEmployee()).date(cur).build());
            att.setStatus("ON_LEAVE");
            att.setLeaveRequestId(lr.getId());
            attendenceRepo.save(att);
            d = d.plusDays(1);
        }
    }

    // ──────────────────────────────────────────────────────────────────────
    // Query methods
    // ──────────────────────────────────────────────────────────────────────
    @Override @Transactional(readOnly = true)
    public List<LeaveResponse> getAllPendingRequests() {
        return leaveRequestRepo.findAllPendingRequests().stream()
                .map(lr -> {
                    // Attach team availability report for HR to see
                    TeamAvailabilityReport report = null;
                    Employee emp = lr.getEmployee();
                    if (emp.getTeamDepartment() != null && emp.getTeamDepartment() != Department.ADMINISTRATION) {
                        report = teamAvailabilityService.getTeamAvailability(
                                emp.getTeamDepartment(), lr.getFromDate(), lr.getToDate(), emp.getEmployeeId());
                    }
                    return mapToResponse(lr, report);
                }).collect(Collectors.toList());
    }

    @Override @Transactional(readOnly = true)
    public List<LeaveResponse> getAllHrApprovedRequests() {
        return leaveRequestRepo.findAllHrApprovedRequests().stream()
                .map(lr -> mapToResponse(lr, null)).collect(Collectors.toList());
    }

    @Override @Transactional(readOnly = true)
    public List<LeaveResponse> getEmployeeLeaveHistory(Employee employee) {
        return leaveRequestRepo.findByEmployeeOrderByCreatedAtDesc(employee).stream()
                .map(lr -> mapToResponse(lr, null)).collect(Collectors.toList());
    }

    @Override @Transactional(readOnly = true)
    public LeaveResponse getLeaveById(Long id) {
        return leaveRequestRepo.findById(id).map(lr -> mapToResponse(lr, null))
                .orElseThrow(() -> new LeaveManagementException("Leave not found: " + id));
    }

    @Override @Transactional(readOnly = true)
    public LeaveBalanceResponse getLeaveBalance(Employee employee) {
        LeaveBalance b = leaveBalanceRepo.findByEmployee(employee)
                .orElse(LeaveBalance.builder().employee(employee).monthlyQuota(1)
                        .takenThisMonth(0).totalTakenThisYear(0).holidaysAvailed(0)
                        .trackingMonth(LocalDate.now().getMonthValue()).trackingYear(LocalDate.now().getYear()).build());
        return LeaveBalanceResponse.builder()
                .employeeId(employee.getId()).employeeName(employee.getName())
                .employeeIdStr(employee.getEmployeeId())
                .monthlyQuota(b.getMonthlyQuota()).takenThisMonth(b.getTakenThisMonth())
                .remainingThisMonth(b.getMonthlyQuota() - b.getTakenThisMonth())
                .totalTakenThisYear(b.getTotalTakenThisYear()).holidaysAvailed(b.getHolidaysAvailed())
                .trackingMonth(b.getTrackingMonth()).trackingYear(b.getTrackingYear()).build();
    }

    @Override @Transactional(readOnly = true)
    public List<LeaveResponse> getAllLeaves() {
        return leaveRequestRepo.findAll().stream().map(lr -> mapToResponse(lr, null)).collect(Collectors.toList());
    }

    // ──────────────────────────────────────────────────────────────────────
    // Team Leave Calendar — month view of who's on leave + holidays
    // ──────────────────────────────────────────────────────────────────────
    @Override @Transactional(readOnly = true)
    public com.QuantumParadigm.LeaveManagement.DTO.TeamCalendarResponse getTeamCalendar(
            Department department, int month, int year) {

        // 1. Work out the first and last date of the requested month
        LocalDate monthStart = LocalDate.of(year, month, 1);
        LocalDate monthEnd   = monthStart.withDayOfMonth(monthStart.lengthOfMonth());

        // 2. Fetch all leaves overlapping this month — filtered by department if given,
        //    otherwise company-wide. Rejected leaves are already excluded by the query.
        List<LeaveRequest> leaves = (department != null)
                ? leaveRequestRepo.findCalendarLeavesByDepartment(department, monthStart, monthEnd)
                : leaveRequestRepo.findCalendarLeavesAll(monthStart, monthEnd);

        // 3. Fetch national holidays for this year, keep only the ones falling in this month
        List<com.QuantumParadigm.LeaveManagement.Entity.NationalHoliday> holidays =
                holidayRepo.findByYear(year).stream()
                        .filter(h -> !h.getDate().isBefore(monthStart) && !h.getDate().isAfter(monthEnd))
                        .collect(Collectors.toList());

        // 4. Build one CalendarDayDto for every single day of the month
        List<com.QuantumParadigm.LeaveManagement.DTO.CalendarDayDto> days = new java.util.ArrayList<>();

        for (LocalDate day = monthStart; !day.isAfter(monthEnd); day = day.plusDays(1)) {
            final LocalDate currentDay = day;

            // Is this day a holiday?
            String holidayName = holidays.stream()
                    .filter(h -> h.getDate().equals(currentDay))
                    .map(com.QuantumParadigm.LeaveManagement.Entity.NationalHoliday::getOccasion)
                    .findFirst().orElse(null);

            // Which employees are on leave covering this day?
            List<com.QuantumParadigm.LeaveManagement.DTO.CalendarLeaveEntryDto> entriesForDay = leaves.stream()
                    .filter(lr -> !currentDay.isBefore(lr.getFromDate()) && !currentDay.isAfter(lr.getToDate()))
                    .map(lr -> com.QuantumParadigm.LeaveManagement.DTO.CalendarLeaveEntryDto.builder()
                            .employeeId(lr.getEmployee().getEmployeeId())
                            .employeeName(lr.getEmployee().getName())
                            .designation(lr.getEmployee().getDesignation())
                            .leaveType(lr.getLeaveType().name())
                            .status(lr.getStatus().name())
                            .build())
                    .collect(Collectors.toList());

            days.add(com.QuantumParadigm.LeaveManagement.DTO.CalendarDayDto.builder()
                    .date(currentDay)
                    .dayOfWeek(currentDay.getDayOfWeek().name())
                    .isHoliday(holidayName != null)
                    .holidayName(holidayName)
                    .employeesOnLeave(entriesForDay)
                    .build());
        }

        // 5. Wrap everything into the final response
        return com.QuantumParadigm.LeaveManagement.DTO.TeamCalendarResponse.builder()
                .department(department != null ? department.name() : "ALL")
                .month(month)
                .year(year)
                .days(days)
                .build();
    }

    // ──────────────────────────────────────────────────────────────────────
    // Mapper
    // ──────────────────────────────────────────────────────────────────────
    private LeaveResponse mapToResponse(LeaveRequest lr, TeamAvailabilityReport report) {
        return LeaveResponse.builder()
                .id(lr.getId())
                .employeeId(lr.getEmployee().getId())
                .employeeName(lr.getEmployee().getName())
                .employeeEmail(lr.getEmployee().getEmail())
                .employeeIdStr(lr.getEmployee().getEmployeeId())
                .department(lr.getEmployee().getDepartment())
                .leaveType(lr.getLeaveType())
                .fromDate(lr.getFromDate()).toDate(lr.getToDate())
                .numberOfDays(lr.getNumberOfDays()).reason(lr.getReason())
                .status(lr.getStatus())
                .hrComments(lr.getHrComments()).hrActionBy(lr.getHrActionBy()).hrActionAt(lr.getHrActionAt())
                .adminComments(lr.getAdminComments()).adminActionBy(lr.getAdminActionBy()).adminActionAt(lr.getAdminActionAt())
                .riskScore(lr.getRiskScore()).analysisNotes(lr.getAnalysisNotes())
                .isNationalHoliday(lr.getIsNationalHoliday()).createdAt(lr.getCreatedAt())
                .teamAvailabilityReport(report)
                .build();
    }
}