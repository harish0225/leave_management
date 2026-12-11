//package com.QuantumParadigm.LeaveManagement.Controller;
//
//import java.util.List;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.security.core.Authentication;
//import org.springframework.web.bind.annotation.*;
//import com.QuantumParadigm.LeaveManagement.DTO.*;
//import com.QuantumParadigm.LeaveManagement.Entity.Employee;
//import com.QuantumParadigm.LeaveManagement.ExceptionHandler.LeaveManagementException;
//import com.QuantumParadigm.LeaveManagement.Repository.EmployeeRepository;
//import com.QuantumParadigm.LeaveManagement.ResponseStructure.ApiResponse;
//import com.QuantumParadigm.LeaveManagement.Service.LeaveService;
//import jakarta.validation.Valid;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//
//@RestController @RequestMapping("/api/leave")
//@RequiredArgsConstructor @Slf4j
//public class LeaveController {
//
//    private final LeaveService       leaveService;
//    private final EmployeeRepository employeeRepo;
//
//    /** POST /api/leave/apply — Employee applies */
//    @PostMapping("/apply")
//    @PreAuthorize("hasRole('EMPLOYEE')")
//    public ResponseEntity<ApiResponse<LeaveResponse>> applyLeave(
//            @Valid @RequestBody LeaveApplicationRequest req, Authentication auth) {
//        return ResponseEntity.ok(ApiResponse.success(
//                "Leave submitted. HR will be notified by email.",
//                leaveService.applyLeave(req, getEmployee(auth))));
//    }
//
//    /** GET /api/leave/my-leaves */
//    @GetMapping("/my-leaves")
//    @PreAuthorize("hasAnyRole('EMPLOYEE','HR','ADMIN')")
//    public ResponseEntity<ApiResponse<List<LeaveResponse>>> getMyLeaves(Authentication auth) {
//        return ResponseEntity.ok(ApiResponse.success("Leave history", leaveService.getEmployeeLeaveHistory(getEmployee(auth))));
//    }
//
//    /** GET /api/leave/my-balance */
//    @GetMapping("/my-balance")
//    @PreAuthorize("hasAnyRole('EMPLOYEE','HR','ADMIN')")
//    public ResponseEntity<ApiResponse<LeaveBalanceResponse>> getMyBalance(Authentication auth) {
//        return ResponseEntity.ok(ApiResponse.success("Balance", leaveService.getLeaveBalance(getEmployee(auth))));
//    }
//
//    /** GET /api/leave/{id} */
//    @GetMapping("/{id}")
//    @PreAuthorize("hasAnyRole('EMPLOYEE','HR','ADMIN')")
//    public ResponseEntity<ApiResponse<LeaveResponse>> getLeaveById(@PathVariable Long id) {
//        return ResponseEntity.ok(ApiResponse.success("Leave", leaveService.getLeaveById(id)));
//    }
//
//    // ── HR ──────────────────────────────────────────────────────────────
//    /** GET /api/leave/hr/pending — HR views pending + team availability */
//    @GetMapping("/hr/pending")
//    @PreAuthorize("hasRole('HR')")
//    public ResponseEntity<ApiResponse<List<LeaveResponse>>> getPendingRequests() {
//        return ResponseEntity.ok(ApiResponse.success("Pending requests (with team availability)", leaveService.getAllPendingRequests()));
//    }
//
//    /** POST /api/leave/hr/action/{leaveId} — HR approves/rejects via Postman */
//    @PostMapping("/hr/action/{leaveId}")
//    @PreAuthorize("hasRole('HR')")
//    public ResponseEntity<ApiResponse<LeaveResponse>> hrAction(
//            @PathVariable Long leaveId, @RequestBody HrActionRequest req, Authentication auth) {
//        return ResponseEntity.ok(ApiResponse.success("HR action done", leaveService.hrAction(leaveId, req, getEmployee(auth))));
//    }
//
//    // ── Admin ────────────────────────────────────────────────────────────
//    /** GET /api/leave/admin/hr-approved */
//    @GetMapping("/admin/hr-approved")
//    @PreAuthorize("hasRole('ADMIN')")
//    public ResponseEntity<ApiResponse<List<LeaveResponse>>> getHrApprovedRequests() {
//        return ResponseEntity.ok(ApiResponse.success("HR Approved", leaveService.getAllHrApprovedRequests()));
//    }
//
//    /** POST /api/leave/admin/action/{leaveId} */
//    @PostMapping("/admin/action/{leaveId}")
//    @PreAuthorize("hasRole('ADMIN')")
//    public ResponseEntity<ApiResponse<LeaveResponse>> adminAction(
//            @PathVariable Long leaveId, @RequestBody AdminActionRequest req, Authentication auth) {
//        return ResponseEntity.ok(ApiResponse.success("Admin final decision done", leaveService.adminAction(leaveId, req, getEmployee(auth))));
//    }
//
//    /** GET /api/leave/admin/all */
//    @GetMapping("/admin/all")
//    @PreAuthorize("hasRole('ADMIN')")
//    public ResponseEntity<ApiResponse<List<LeaveResponse>>> getAllLeaves() {
//        return ResponseEntity.ok(ApiResponse.success("All leaves", leaveService.getAllLeaves()));
//    }
//
//    // ── Email token actions (no JWT needed — HR/Admin click from email) ──
//    /** GET /api/leave/hr-action?token=xxx&action=APPROVE */
//    @GetMapping("/hr-action")
//    public ResponseEntity<String> hrActionByEmail(@RequestParam String token, @RequestParam String action) {
//        LeaveResponse r = leaveService.hrActionByToken(token, action);
//        boolean approve = "APPROVE".equalsIgnoreCase(action);
//        String color = approve ? "#4CAF50" : "#f44336";
//        String msg   = approve ? "✅ Approved! Forwarded to Admin for final approval."
//                               : "❌ Rejected. Employee has been notified.";
//        return ResponseEntity.ok().header("Content-Type","text/html").body(
//            "<html><body style='font-family:Arial;text-align:center;padding:60px'>" +
//            "<div style='max-width:500px;margin:auto;background:#fff;border-radius:12px;padding:40px;box-shadow:0 4px 15px rgba(0,0,0,.1)'>" +
//            "<h2 style='color:"+color+"'>Leave Request "+(approve?"APPROVED ✅":"REJECTED ❌")+"</h2>" +
//            "<p>Employee: <strong>"+r.getEmployeeName()+"</strong></p>" +
//            "<p>Dates: "+r.getFromDate()+" to "+r.getToDate()+"</p>" +
//            "<p style='color:#555'>"+msg+"</p></div></body></html>");
//    }
//
//    /** GET /api/leave/admin-action?token=xxx&action=APPROVE */
//    @GetMapping("/admin-action")
//    public ResponseEntity<String> adminActionByEmail(@RequestParam String token, @RequestParam String action) {
//        LeaveResponse r = leaveService.adminActionByToken(token, action);
//        boolean approve = "APPROVE".equalsIgnoreCase(action);
//        String color = approve ? "#4CAF50" : "#f44336";
//        return ResponseEntity.ok().header("Content-Type","text/html").body(
//            "<html><body style='font-family:Arial;text-align:center;padding:60px'>" +
//            "<div style='max-width:500px;margin:auto;background:#fff;border-radius:12px;padding:40px;box-shadow:0 4px 15px rgba(0,0,0,.1)'>" +
//            "<h2 style='color:"+color+"'>Final Decision: "+(approve?"APPROVED ✅":"REJECTED ❌")+"</h2>" +
//            "<p>Employee: <strong>"+r.getEmployeeName()+"</strong></p>" +
//            "<p>Dates: "+r.getFromDate()+" to "+r.getToDate()+"</p>" +
//            "<p style='color:#555'>Employee has been notified by email.</p></div></body></html>");
//    }
//
//    private Employee getEmployee(Authentication auth) {
//        return employeeRepo.findByEmail(auth.getName())
//                .orElseThrow(() -> new LeaveManagementException("User not found: " + auth.getName()));
//    }
//}




//revet message
//package com.QuantumParadigm.LeaveManagement.Controller;
//
//import java.util.List;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.access.prepost.PreAuthorize;
//import org.springframework.security.core.Authentication;
//import org.springframework.web.bind.annotation.*;
//import com.QuantumParadigm.LeaveManagement.DTO.*;
//import com.QuantumParadigm.LeaveManagement.Entity.Employee;
//import com.QuantumParadigm.LeaveManagement.ExceptionHandler.LeaveManagementException;
//import com.QuantumParadigm.LeaveManagement.Repository.EmployeeRepository;
//import com.QuantumParadigm.LeaveManagement.ResponseStructure.ApiResponse;
//import com.QuantumParadigm.LeaveManagement.Service.LeaveService;
//import jakarta.validation.Valid;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//
//@RestController @RequestMapping("/api/leave")
//@RequiredArgsConstructor @Slf4j
//public class LeaveController {
//
//    private final LeaveService       leaveService;
//    private final EmployeeRepository employeeRepo;
//
//    /** POST /api/leave/apply — Employee applies */
//    @PostMapping("/apply")
//    @PreAuthorize("hasRole('EMPLOYEE')")
//    public ResponseEntity<ApiResponse<LeaveResponse>> applyLeave(
//            @Valid @RequestBody LeaveApplicationRequest req, Authentication auth) {
//        return ResponseEntity.ok(ApiResponse.success(
//                "Leave submitted. HR will be notified by email.",
//                leaveService.applyLeave(req, getEmployee(auth))));
//    }
//
//    /** GET /api/leave/my-leaves */
//    @GetMapping("/my-leaves")
//    @PreAuthorize("hasAnyRole('EMPLOYEE','HR','ADMIN')")
//    public ResponseEntity<ApiResponse<List<LeaveResponse>>> getMyLeaves(Authentication auth) {
//        return ResponseEntity.ok(ApiResponse.success("Leave history", leaveService.getEmployeeLeaveHistory(getEmployee(auth))));
//    }
//
//    /** GET /api/leave/my-balance */
//    @GetMapping("/my-balance")
//    @PreAuthorize("hasAnyRole('EMPLOYEE','HR','ADMIN')")
//    public ResponseEntity<ApiResponse<LeaveBalanceResponse>> getMyBalance(Authentication auth) {
//        return ResponseEntity.ok(ApiResponse.success("Balance", leaveService.getLeaveBalance(getEmployee(auth))));
//    }
//
//    /** GET /api/leave/{id} */
//    @GetMapping("/{id}")
//    @PreAuthorize("hasAnyRole('EMPLOYEE','HR','ADMIN')")
//    public ResponseEntity<ApiResponse<LeaveResponse>> getLeaveById(@PathVariable Long id) {
//        return ResponseEntity.ok(ApiResponse.success("Leave", leaveService.getLeaveById(id)));
//    }
//
//    // ── HR ──────────────────────────────────────────────────────────────
//    /** GET /api/leave/hr/pending — HR views pending + team availability */
//    @GetMapping("/hr/pending")
//    @PreAuthorize("hasRole('HR')")
//    public ResponseEntity<ApiResponse<List<LeaveResponse>>> getPendingRequests() {
//        return ResponseEntity.ok(ApiResponse.success("Pending requests (with team availability)", leaveService.getAllPendingRequests()));
//    }
//
//    /** POST /api/leave/hr/action/{leaveId} — HR approves/rejects via Postman */
//    @PostMapping("/hr/action/{leaveId}")
//    @PreAuthorize("hasRole('HR')")
//    public ResponseEntity<ApiResponse<LeaveResponse>> hrAction(
//            @PathVariable Long leaveId, @RequestBody HrActionRequest req, Authentication auth) {
//        return ResponseEntity.ok(ApiResponse.success("HR action done", leaveService.hrAction(leaveId, req, getEmployee(auth))));
//    }
//
//    // ── Admin ────────────────────────────────────────────────────────────
//    /** GET /api/leave/admin/hr-approved */
//    @GetMapping("/admin/hr-approved")
//    @PreAuthorize("hasRole('ADMIN')")
//    public ResponseEntity<ApiResponse<List<LeaveResponse>>> getHrApprovedRequests() {
//        return ResponseEntity.ok(ApiResponse.success("HR Approved", leaveService.getAllHrApprovedRequests()));
//    }
//
//    /** POST /api/leave/admin/action/{leaveId} */
//    @PostMapping("/admin/action/{leaveId}")
//    @PreAuthorize("hasRole('ADMIN')")
//    public ResponseEntity<ApiResponse<LeaveResponse>> adminAction(
//            @PathVariable Long leaveId, @RequestBody AdminActionRequest req, Authentication auth) {
//        return ResponseEntity.ok(ApiResponse.success("Admin final decision done", leaveService.adminAction(leaveId, req, getEmployee(auth))));
//    }
//
//    /** GET /api/leave/admin/all */
//    @GetMapping("/admin/all")
//    @PreAuthorize("hasRole('ADMIN')")
//    public ResponseEntity<ApiResponse<List<LeaveResponse>>> getAllLeaves() {
//        return ResponseEntity.ok(ApiResponse.success("All leaves", leaveService.getAllLeaves()));
//    }
//
//    /** GET /api/leave/admin/hr-rejected — Admin views all HR-rejected leaves */
//    @GetMapping("/admin/hr-rejected")
//    @PreAuthorize("hasRole('ADMIN')")
//    public ResponseEntity<ApiResponse<List<LeaveResponse>>> getHrRejectedLeaves() {
//        return ResponseEntity.ok(ApiResponse.success("HR Rejected leaves",
//                leaveService.getAllLeaves().stream()
//                        .filter(l -> l.getStatus().name().equals("HR_REJECTED"))
//                        .collect(java.util.stream.Collectors.toList())));
//    }
//
//    /** POST /api/leave/admin/revert/{leaveId} — Admin reverts HR rejection via Postman
//     *  Body: { "reason": "Employee needs leave urgently" }
//     */
//    @PostMapping("/admin/revert/{leaveId}")
//    @PreAuthorize("hasRole('ADMIN')")
//    public ResponseEntity<ApiResponse<LeaveResponse>> revertHrRejection(
//            @PathVariable Long leaveId,
//            @RequestBody java.util.Map<String, String> body,
//            Authentication auth) {
//        String reason = body.getOrDefault("reason", "Admin override — please reconsider");
//        return ResponseEntity.ok(ApiResponse.success(
//                "HR rejection reverted. HR has been notified to re-review.",
//                leaveService.revertHrRejection(leaveId, reason, getEmployee(auth))));
//    }
//
//    // ── Email token actions (no JWT needed — HR/Admin click from email) ──
//    /** GET /api/leave/hr-action?token=xxx&action=APPROVE */
//    @GetMapping("/hr-action")
//    public ResponseEntity<String> hrActionByEmail(@RequestParam String token, @RequestParam String action) {
//        LeaveResponse r = leaveService.hrActionByToken(token, action);
//        boolean approve = "APPROVE".equalsIgnoreCase(action);
//        String color = approve ? "#4CAF50" : "#f44336";
//        String msg   = approve ? "✅ Approved! Forwarded to Admin for final approval."
//                               : "❌ Rejected. Employee has been notified.";
//        return ResponseEntity.ok().header("Content-Type","text/html").body(
//            "<html><body style='font-family:Arial;text-align:center;padding:60px'>" +
//            "<div style='max-width:500px;margin:auto;background:#fff;border-radius:12px;padding:40px;box-shadow:0 4px 15px rgba(0,0,0,.1)'>" +
//            "<h2 style='color:"+color+"'>Leave Request "+(approve?"APPROVED ✅":"REJECTED ❌")+"</h2>" +
//            "<p>Employee: <strong>"+r.getEmployeeName()+"</strong></p>" +
//            "<p>Dates: "+r.getFromDate()+" to "+r.getToDate()+"</p>" +
//            "<p style='color:#555'>"+msg+"</p></div></body></html>");
//    }
//
//    /** GET /api/leave/admin-action?token=xxx&action=APPROVE */
//    @GetMapping("/admin-action")
//    public ResponseEntity<String> adminActionByEmail(@RequestParam String token, @RequestParam String action) {
//        LeaveResponse r = leaveService.adminActionByToken(token, action);
//        boolean approve = "APPROVE".equalsIgnoreCase(action);
//        String color = approve ? "#4CAF50" : "#f44336";
//        return ResponseEntity.ok().header("Content-Type","text/html;charset=UTF-8").body(
//            "<html><body style='font-family:Arial;text-align:center;padding:60px'>" +
//            "<div style='max-width:500px;margin:auto;background:#fff;border-radius:12px;padding:40px;box-shadow:0 4px 15px rgba(0,0,0,.1)'>" +
//            "<h2 style='color:"+color+"'>Final Decision: "+(approve?"APPROVED ✅":"REJECTED ❌")+"</h2>" +
//            "<p>Employee: <strong>"+r.getEmployeeName()+"</strong></p>" +
//            "<p>Dates: "+r.getFromDate()+" to "+r.getToDate()+"</p>" +
//            "<p style='color:#555'>Employee has been notified by email.</p>" +
//            "</div></body></html>");
//    }
//
//    /** GET /api/leave/admin-revert?token=xxx — Admin reverts HR rejection via email button */
//    @GetMapping("/admin-revert")
//    public ResponseEntity<String> revertHrRejectionByEmail(@RequestParam String token) {
//        LeaveResponse r = leaveService.revertHrRejectionByToken(token);
//        return ResponseEntity.ok().header("Content-Type","text/html;charset=UTF-8").body(
//            "<html><body style='font-family:Arial;text-align:center;padding:60px'>" +
//            "<div style='max-width:500px;margin:auto;background:#fff;border-radius:12px;padding:40px;box-shadow:0 4px 15px rgba(0,0,0,.1)'>" +
//            "<h2 style='color:#FF9800'>↩️ HR Rejection Reverted</h2>" +
//            "<p>Employee: <strong>"+r.getEmployeeName()+"</strong></p>" +
//            "<p>Dates: "+r.getFromDate()+" to "+r.getToDate()+"</p>" +
//            "<p style='color:#555'>Leave is back to <strong>PENDING</strong>. HR has been notified to re-review with your instructions.</p>" +
//            "</div></body></html>");
//    }
//
//    private Employee getEmployee(Authentication auth) {
//        return employeeRepo.findByEmail(auth.getName())
//                .orElseThrow(() -> new LeaveManagementException("User not found: " + auth.getName()));
//    }
//}





















//for calender


package com.QuantumParadigm.LeaveManagement.Controller;

import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.QuantumParadigm.LeaveManagement.DTO.*;
import com.QuantumParadigm.LeaveManagement.Entity.Employee;
import com.QuantumParadigm.LeaveManagement.ExceptionHandler.LeaveManagementException;
import com.QuantumParadigm.LeaveManagement.Repository.EmployeeRepository;
import com.QuantumParadigm.LeaveManagement.ResponseStructure.ApiResponse;
import com.QuantumParadigm.LeaveManagement.Service.LeaveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController @RequestMapping("/api/leave")
@RequiredArgsConstructor @Slf4j
public class LeaveController {

    private final LeaveService       leaveService;
    private final EmployeeRepository employeeRepo;

    /** POST /api/leave/apply — Employee applies */
    @PostMapping("/apply")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public ResponseEntity<ApiResponse<LeaveResponse>> applyLeave(
            @Valid @RequestBody LeaveApplicationRequest req, Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success(
                "Leave submitted. HR will be notified by email.",
                leaveService.applyLeave(req, getEmployee(auth))));
    }

    /** GET /api/leave/my-leaves */
    @GetMapping("/my-leaves")
    @PreAuthorize("hasAnyRole('EMPLOYEE','HR','ADMIN')")
    public ResponseEntity<ApiResponse<List<LeaveResponse>>> getMyLeaves(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("Leave history", leaveService.getEmployeeLeaveHistory(getEmployee(auth))));
    }

    /** GET /api/leave/my-balance */
    @GetMapping("/my-balance")
    @PreAuthorize("hasAnyRole('EMPLOYEE','HR','ADMIN')")
    public ResponseEntity<ApiResponse<LeaveBalanceResponse>> getMyBalance(Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("Balance", leaveService.getLeaveBalance(getEmployee(auth))));
    }

    /** GET /api/leave/{id} */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('EMPLOYEE','HR','ADMIN')")
    public ResponseEntity<ApiResponse<LeaveResponse>> getLeaveById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Leave", leaveService.getLeaveById(id)));
    }

    // ── HR ──────────────────────────────────────────────────────────────
    /** GET /api/leave/hr/pending — HR views pending + team availability */
    @GetMapping("/hr/pending")
    @PreAuthorize("hasRole('HR')")
    public ResponseEntity<ApiResponse<List<LeaveResponse>>> getPendingRequests() {
        return ResponseEntity.ok(ApiResponse.success("Pending requests (with team availability)", leaveService.getAllPendingRequests()));
    }

    /** POST /api/leave/hr/action/{leaveId} — HR approves/rejects via Postman */
    @PostMapping("/hr/action/{leaveId}")
    @PreAuthorize("hasRole('HR')")
    public ResponseEntity<ApiResponse<LeaveResponse>> hrAction(
            @PathVariable Long leaveId, @RequestBody HrActionRequest req, Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("HR action done", leaveService.hrAction(leaveId, req, getEmployee(auth))));
    }

    // ── Admin ────────────────────────────────────────────────────────────
    /** GET /api/leave/admin/hr-approved */
    @GetMapping("/admin/hr-approved")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<LeaveResponse>>> getHrApprovedRequests() {
        return ResponseEntity.ok(ApiResponse.success("HR Approved", leaveService.getAllHrApprovedRequests()));
    }

    /** POST /api/leave/admin/action/{leaveId} */
    @PostMapping("/admin/action/{leaveId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<LeaveResponse>> adminAction(
            @PathVariable Long leaveId, @RequestBody AdminActionRequest req, Authentication auth) {
        return ResponseEntity.ok(ApiResponse.success("Admin final decision done", leaveService.adminAction(leaveId, req, getEmployee(auth))));
    }

    /** GET /api/leave/admin/all */
    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<LeaveResponse>>> getAllLeaves() {
        return ResponseEntity.ok(ApiResponse.success("All leaves", leaveService.getAllLeaves()));
    }

    /** GET /api/leave/admin/hr-rejected — Admin views all HR-rejected leaves */
    @GetMapping("/admin/hr-rejected")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<LeaveResponse>>> getHrRejectedLeaves() {
        return ResponseEntity.ok(ApiResponse.success("HR Rejected leaves",
                leaveService.getAllLeaves().stream()
                        .filter(l -> l.getStatus().name().equals("HR_REJECTED"))
                        .collect(java.util.stream.Collectors.toList())));
    }

    /** POST /api/leave/admin/revert/{leaveId} — Admin reverts HR rejection via Postman
     *  Body: { "reason": "Employee needs leave urgently" }
     */
    @PostMapping("/admin/revert/{leaveId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<LeaveResponse>> revertHrRejection(
            @PathVariable Long leaveId,
            @RequestBody java.util.Map<String, String> body,
            Authentication auth) {
        String reason = body.getOrDefault("reason", "Admin override — please reconsider");
        return ResponseEntity.ok(ApiResponse.success(
                "HR rejection reverted. HR has been notified to re-review.",
                leaveService.revertHrRejection(leaveId, reason, getEmployee(auth))));
    }

    /** GET /api/leave/calendar?month=10&year=2026&department=IT_TEAM
     *  department is OPTIONAL — omit it for a company-wide calendar (Admin use case).
     *  Employees/HR will typically pass their own team's department.
     */
    @GetMapping("/calendar")
    @PreAuthorize("hasAnyRole('EMPLOYEE','HR','ADMIN')")
    public ResponseEntity<ApiResponse<TeamCalendarResponse>> getTeamCalendar(
            @RequestParam int month,
            @RequestParam int year,
            @RequestParam(required = false) com.QuantumParadigm.LeaveManagement.Enums.Department department) {
        return ResponseEntity.ok(ApiResponse.success(
                "Team calendar", leaveService.getTeamCalendar(department, month, year)));
    }

    // ── Email token actions (no JWT needed — HR/Admin click from email) ──
    /** GET /api/leave/hr-action?token=xxx&action=APPROVE */
    @GetMapping("/hr-action")
    public ResponseEntity<String> hrActionByEmail(@RequestParam String token, @RequestParam String action) {
        LeaveResponse r = leaveService.hrActionByToken(token, action);
        boolean approve = "APPROVE".equalsIgnoreCase(action);
        String color = approve ? "#4CAF50" : "#f44336";
        String msg   = approve ? "✅ Approved! Forwarded to Admin for final approval."
                               : "❌ Rejected. Employee has been notified.";
        return ResponseEntity.ok().header("Content-Type","text/html").body(
            "<html><body style='font-family:Arial;text-align:center;padding:60px'>" +
            "<div style='max-width:500px;margin:auto;background:#fff;border-radius:12px;padding:40px;box-shadow:0 4px 15px rgba(0,0,0,.1)'>" +
            "<h2 style='color:"+color+"'>Leave Request "+(approve?"APPROVED ✅":"REJECTED ❌")+"</h2>" +
            "<p>Employee: <strong>"+r.getEmployeeName()+"</strong></p>" +
            "<p>Dates: "+r.getFromDate()+" to "+r.getToDate()+"</p>" +
            "<p style='color:#555'>"+msg+"</p></div></body></html>");
    }

    /** GET /api/leave/admin-action?token=xxx&action=APPROVE */
    @GetMapping("/admin-action")
    public ResponseEntity<String> adminActionByEmail(@RequestParam String token, @RequestParam String action) {
        LeaveResponse r = leaveService.adminActionByToken(token, action);
        boolean approve = "APPROVE".equalsIgnoreCase(action);
        String color = approve ? "#4CAF50" : "#f44336";
        return ResponseEntity.ok().header("Content-Type","text/html;charset=UTF-8").body(
            "<html><body style='font-family:Arial;text-align:center;padding:60px'>" +
            "<div style='max-width:500px;margin:auto;background:#fff;border-radius:12px;padding:40px;box-shadow:0 4px 15px rgba(0,0,0,.1)'>" +
            "<h2 style='color:"+color+"'>Final Decision: "+(approve?"APPROVED ✅":"REJECTED ❌")+"</h2>" +
            "<p>Employee: <strong>"+r.getEmployeeName()+"</strong></p>" +
            "<p>Dates: "+r.getFromDate()+" to "+r.getToDate()+"</p>" +
            "<p style='color:#555'>Employee has been notified by email.</p>" +
            "</div></body></html>");
    }

    /** GET /api/leave/admin-revert?token=xxx — Admin reverts HR rejection via email button */
    @GetMapping("/admin-revert")
    public ResponseEntity<String> revertHrRejectionByEmail(@RequestParam String token) {
        LeaveResponse r = leaveService.revertHrRejectionByToken(token);
        return ResponseEntity.ok().header("Content-Type","text/html;charset=UTF-8").body(
            "<html><body style='font-family:Arial;text-align:center;padding:60px'>" +
            "<div style='max-width:500px;margin:auto;background:#fff;border-radius:12px;padding:40px;box-shadow:0 4px 15px rgba(0,0,0,.1)'>" +
            "<h2 style='color:#FF9800'>↩️ HR Rejection Reverted</h2>" +
            "<p>Employee: <strong>"+r.getEmployeeName()+"</strong></p>" +
            "<p>Dates: "+r.getFromDate()+" to "+r.getToDate()+"</p>" +
            "<p style='color:#555'>Leave is back to <strong>PENDING</strong>. HR has been notified to re-review with your instructions.</p>" +
            "</div></body></html>");
    }

    private Employee getEmployee(Authentication auth) {
        return employeeRepo.findByEmail(auth.getName())
                .orElseThrow(() -> new LeaveManagementException("User not found: " + auth.getName()));
    }
}