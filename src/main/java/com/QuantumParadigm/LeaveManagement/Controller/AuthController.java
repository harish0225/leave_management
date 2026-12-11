package com.QuantumParadigm.LeaveManagement.Controller;

import java.time.LocalDate;
import java.time.LocalDate;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.QuantumParadigm.LeaveManagement.DTO.EmployeeRegisterationRequest;
import com.QuantumParadigm.LeaveManagement.DTO.LoginRequest;
import com.QuantumParadigm.LeaveManagement.DTO.LoginResponse;
import com.QuantumParadigm.LeaveManagement.Entity.Employee;
import com.QuantumParadigm.LeaveManagement.Entity.LeaveBalance;
import com.QuantumParadigm.LeaveManagement.ExceptionHandler.LeaveManagementException;
import com.QuantumParadigm.LeaveManagement.JWT.Utilities.JwtUtil;
import com.QuantumParadigm.LeaveManagement.Repository.EmployeeRepository;
import com.QuantumParadigm.LeaveManagement.Repository.LeaveBalanceRepository;
import com.QuantumParadigm.LeaveManagement.ResponseStructure.ApiResponse;
import com.QuantumParadigm.LeaveManagement.Service.TeamAvailabilityService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor @Slf4j
public class AuthController {

    private final AuthenticationManager    authManager;
    private final EmployeeRepository       employeeRepo;
    private final LeaveBalanceRepository   leaveBalanceRepo;
    private final PasswordEncoder          encoder;
    private final JwtUtil                  jwtUtil;
    private final TeamAvailabilityService  teamAvailabilityService; // NEW

    /** POST /api/auth/login */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest req) {
        try { authManager.authenticate(new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword())); }
        catch (BadCredentialsException e) { throw new LeaveManagementException("Invalid email or password"); }

        Employee emp = employeeRepo.findByEmail(req.getEmail())
                .orElseThrow(() -> new LeaveManagementException("Employee not found"));

        LoginResponse resp = LoginResponse.builder()
                .token(jwtUtil.generateToken(req.getEmail()))
                .employeeId(emp.getEmployeeId()).name(emp.getName())
                .email(emp.getEmail()).role(emp.getRole()).message("Login successful").build();

        return ResponseEntity.ok(ApiResponse.success("Login successful", resp));
    }

    /**
     * POST /api/auth/register
     *
     * NEW field required: "teamDepartment"
     * Values: IT_TEAM | DESIGN_TEAM | PRODUCTION_TEAM |
     *         SALES_MARKETING_TEAM | HR_TEAM | ACCOUNTS_TEAM | ADMINISTRATION
     *
     * Example body:
     * {
     *   "name": "Ravi Kumar",
     *   "email": "ravi@company.com",
     *   "password": "Pass@123",
     *   "employeeId": "EMP010",
     *   "teamDepartment": "IT_TEAM",
     *   "designation": "Backend Developer",
     *   "phone": "9876543210",
     *   "role": "EMPLOYEE"
     * }
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<String>> register(@Valid @RequestBody EmployeeRegisterationRequest req) {
        if (employeeRepo.existsByEmail(req.getEmail()))
            throw new LeaveManagementException("Email already registered: " + req.getEmail());
        if (employeeRepo.existsByEmployeeId(req.getEmployeeId()))
            throw new LeaveManagementException("Employee ID already exists: " + req.getEmployeeId());

        String deptLabel = req.getTeamDepartment() != null
                ? req.getTeamDepartment().name().replace("_", " ") : "Not Assigned";

        Employee emp = Employee.builder()
                .name(req.getName()).email(req.getEmail())
                .password(encoder.encode(req.getPassword()))
                .employeeId(req.getEmployeeId())
                .department(deptLabel)
                .teamDepartment(req.getTeamDepartment())  // NEW
                .designation(req.getDesignation()).phone(req.getPhone())
                .role(req.getRole()).monthlyLeaveQuota(1).leavesUsedThisMonth(0)
                .leaveQuotaMonth(LocalDate.now().getMonthValue())
                .leaveQuotaYear(LocalDate.now().getYear()).build();

        emp = employeeRepo.save(emp);

        // ── NEW: Sync to team-specific DB ────────────────────────────────
        teamAvailabilityService.syncEmployeeToTeamDb(emp);

        leaveBalanceRepo.save(LeaveBalance.builder().employee(emp).monthlyQuota(1)
                .takenThisMonth(0).totalTakenThisYear(0).holidaysAvailed(0)
                .trackingMonth(LocalDate.now().getMonthValue())
                .trackingYear(LocalDate.now().getYear()).build());

        log.info("Registered: {} ({}) — synced to {} DB", emp.getName(), emp.getRole(), deptLabel);
        return ResponseEntity.ok(ApiResponse.success(
                "Registered: " + emp.getName() + " — team DB synced (" + deptLabel + ")",
                emp.getEmployeeId()));
    }
}