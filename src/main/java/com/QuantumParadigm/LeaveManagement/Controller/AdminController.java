package com.QuantumParadigm.LeaveManagement.Controller;

import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.QuantumParadigm.LeaveManagement.DTO.TeamAvailabilityReport;
import com.QuantumParadigm.LeaveManagement.Entity.*;
import com.QuantumParadigm.LeaveManagement.Enums.Department;
import com.QuantumParadigm.LeaveManagement.ExceptionHandler.LeaveManagementException;
import com.QuantumParadigm.LeaveManagement.Repository.*;
import com.QuantumParadigm.LeaveManagement.ResponseStructure.ApiResponse;
import com.QuantumParadigm.LeaveManagement.Service.TeamAvailabilityService;
import lombok.RequiredArgsConstructor;

@RestController @RequestMapping("/api/admin")
@RequiredArgsConstructor @PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final EmployeeRepository      employeeRepo;
    private final NationalHolidayRepository holidayRepo;
    private final TeamAvailabilityService teamAvailabilityService;

    /** GET /api/admin/employees */
    @GetMapping("/employees")
    public ResponseEntity<ApiResponse<List<Employee>>> getAllEmployees() {
        return ResponseEntity.ok(ApiResponse.success("All employees", employeeRepo.findAll()));
    }

    /** GET /api/admin/employees/{id} */
    @GetMapping("/employees/{id}")
    public ResponseEntity<ApiResponse<Employee>> getEmployee(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Employee",
                employeeRepo.findById(id).orElseThrow(() -> new LeaveManagementException("Not found: " + id))));
    }

    /** DELETE /api/admin/employees/{id} — deactivates in main DB + team DB */
    @DeleteMapping("/employees/{id}")
    public ResponseEntity<ApiResponse<String>> deactivate(@PathVariable Long id) {
        Employee e = employeeRepo.findById(id).orElseThrow(() -> new LeaveManagementException("Not found: " + id));
        e.setIsActive(false);
        employeeRepo.save(e);
        teamAvailabilityService.deactivateInTeamDb(e.getEmployeeId(), e.getTeamDepartment());
        return ResponseEntity.ok(ApiResponse.success("Deactivated in main DB + team DB", e.getName()));
    }

    /**
     * NEW — GET /api/admin/team-availability
     * ?dept=IT_TEAM&from=2026-07-10&to=2026-07-10
     */
    @GetMapping("/team-availability")
    public ResponseEntity<ApiResponse<TeamAvailabilityReport>> teamAvailability(
            @RequestParam Department dept,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(ApiResponse.success("Team availability",
                teamAvailabilityService.getTeamAvailability(dept, from, to, "NONE")));
    }

    // ── Holidays ─────────────────────────────────────────────────────────
    @GetMapping("/holidays")
    public ResponseEntity<ApiResponse<List<NationalHoliday>>> getHolidays() {
        return ResponseEntity.ok(ApiResponse.success("Holidays", holidayRepo.findAll()));
    }

    @PostMapping("/holidays")
    public ResponseEntity<ApiResponse<NationalHoliday>> addHoliday(@RequestBody NationalHoliday h) {
        if (holidayRepo.existsByDate(h.getDate())) throw new LeaveManagementException("Holiday exists: " + h.getDate());
        if (h.getYear() == null) h.setYear(h.getDate().getYear());
        if (h.getDayOfWeek() == null) h.setDayOfWeek(h.getDate().getDayOfWeek().name());
        return ResponseEntity.ok(ApiResponse.success("Holiday added", holidayRepo.save(h)));
    }

    @DeleteMapping("/holidays/{id}")
    public ResponseEntity<ApiResponse<String>> deleteHoliday(@PathVariable Long id) {
        holidayRepo.deleteById(id); return ResponseEntity.ok(ApiResponse.success("Deleted", "ID: " + id));
    }
}
