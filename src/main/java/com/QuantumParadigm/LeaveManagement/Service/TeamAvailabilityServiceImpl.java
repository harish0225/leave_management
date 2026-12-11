package com.QuantumParadigm.LeaveManagement.Service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.QuantumParadigm.LeaveManagement.DTO.TeamAvailabilityReport;
import com.QuantumParadigm.LeaveManagement.DTO.TeamMemberAvailabilityDto;
import com.QuantumParadigm.LeaveManagement.Entity.Employee;
import com.QuantumParadigm.LeaveManagement.Entity.LeaveRequest;
import com.QuantumParadigm.LeaveManagement.Enums.Department;
import com.QuantumParadigm.LeaveManagement.Repository.EmployeeRepository;
import com.QuantumParadigm.LeaveManagement.Repository.LeaveRequestRepository;
import com.QuantumParadigm.LeaveManagement.Repository.NationalHolidayRepository;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class TeamAvailabilityServiceImpl implements TeamAvailabilityService {

    private final EmployeeRepository employeeRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final NationalHolidayRepository nationalHolidayRepository;

    @Value("${team.ds.it.url}")          private String itUrl;
    @Value("${team.ds.it.username}")     private String itUser;
    @Value("${team.ds.it.password}")     private String itPass;
    @Value("${team.ds.design.url}")      private String designUrl;
    @Value("${team.ds.design.username}") private String designUser;
    @Value("${team.ds.design.password}") private String designPass;
    @Value("${team.ds.production.url}")      private String prodUrl;
    @Value("${team.ds.production.username}") private String prodUser;
    @Value("${team.ds.production.password}") private String prodPass;
    @Value("${team.ds.marketing.url}")      private String mktUrl;
    @Value("${team.ds.marketing.username}") private String mktUser;
    @Value("${team.ds.marketing.password}") private String mktPass;
    @Value("${team.ds.hr.url}")          private String hrUrl;
    @Value("${team.ds.hr.username}")     private String hrUser;
    @Value("${team.ds.hr.password}")     private String hrPass;
    @Value("${team.ds.accounts.url}")      private String accUrl;
    @Value("${team.ds.accounts.username}") private String accUser;
    @Value("${team.ds.accounts.password}") private String accPass;

    public TeamAvailabilityServiceImpl(
            EmployeeRepository employeeRepository,
            LeaveRequestRepository leaveRequestRepository,
            NationalHolidayRepository nationalHolidayRepository) {
        this.employeeRepository = employeeRepository;
        this.leaveRequestRepository = leaveRequestRepository;
        this.nationalHolidayRepository = nationalHolidayRepository;
    }

    /** Get a raw JDBC connection directly to the right team DB — no proxy, no routing */
    private Connection getConn(Department dept) throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        if (dept == Department.IT_TEAM)              return DriverManager.getConnection(itUrl,     itUser,     itPass);
        if (dept == Department.DESIGN_TEAM)          return DriverManager.getConnection(designUrl, designUser, designPass);
        if (dept == Department.PRODUCTION_TEAM)      return DriverManager.getConnection(prodUrl,   prodUser,   prodPass);
        if (dept == Department.SALES_MARKETING_TEAM) return DriverManager.getConnection(mktUrl,    mktUser,    mktPass);
        if (dept == Department.HR_TEAM)              return DriverManager.getConnection(hrUrl,     hrUser,     hrPass);
        if (dept == Department.ACCOUNTS_TEAM)        return DriverManager.getConnection(accUrl,    accUser,    accPass);
        throw new IllegalArgumentException("No team DB for: " + dept);
    }

    // ── SYNC ────────────────────────────────────────────────────────────────
    @Override
    public void syncEmployeeToTeamDb(Employee employee) {
        Department dept = employee.getTeamDepartment();
        if (dept == null || dept == Department.ADMINISTRATION) return;

        log.info(">>> syncEmployeeToTeamDb: dept={} empId={}", dept, employee.getEmployeeId());

        try (Connection conn = getConn(dept)) {
            // Check if already exists
            boolean exists = false;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM team_members WHERE employee_id = ?")) {
                ps.setString(1, employee.getEmployeeId());
                ResultSet rs = ps.executeQuery();
                if (rs.next()) exists = rs.getInt(1) > 0;
            }

            if (exists) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE team_members SET name=?, designation=?, email=?, is_active=1, last_synced=NOW() WHERE employee_id=?")) {
                    ps.setString(1, employee.getName());
                    ps.setString(2, employee.getDesignation());
                    ps.setString(3, employee.getEmail());
                    ps.setString(4, employee.getEmployeeId());
                    int rows = ps.executeUpdate();
                    log.info("✅ Updated {} in {} DB — rows={}", employee.getEmployeeId(), dept, rows);
                }
            } else {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO team_members (employee_id, name, designation, email, team_department, is_active, last_synced) VALUES (?,?,?,?,?,1,NOW())")) {
                    ps.setString(1, employee.getEmployeeId());
                    ps.setString(2, employee.getName());
                    ps.setString(3, employee.getDesignation());
                    ps.setString(4, employee.getEmail());
                    ps.setString(5, dept.name());
                    int rows = ps.executeUpdate();
                    log.info("✅ Inserted {} → {} DB — rows={}", employee.getEmployeeId(), dept, rows);
                }
            }
        } catch (Exception e) {
            log.error("❌ syncEmployeeToTeamDb FAILED for {} dept={}: {}", employee.getEmployeeId(), dept, e.getMessage(), e);
        }
    }

    // ── DEACTIVATE ───────────────────────────────────────────────────────────
    @Override
    public void deactivateInTeamDb(String employeeId, Department dept) {
        if (dept == null || dept == Department.ADMINISTRATION) return;
        try (Connection conn = getConn(dept);
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE team_members SET is_active=0 WHERE employee_id=?")) {
            ps.setString(1, employeeId);
            ps.executeUpdate();
            log.info("✅ Deactivated {} in {} DB", employeeId, dept);
        } catch (Exception e) {
            log.error("❌ deactivateInTeamDb FAILED: {}", e.getMessage(), e);
        }
    }

    // ── TEAM AVAILABILITY REPORT ─────────────────────────────────────────────
    @Override
    @Transactional(transactionManager = "transactionManager", readOnly = true)
    public TeamAvailabilityReport getTeamAvailability(
            Department dept, LocalDate from, LocalDate to, String applicantId) {

        if (dept == null || dept == Department.ADMINISTRATION) {
            return TeamAvailabilityReport.builder()
                    .teamName("Administration").summary("No team DB for admin role.").build();
        }

        log.info("Team availability: dept={} {} to {}", dept, from, to);

        List<TeamMemberRow> members = new ArrayList<>();
        try (Connection conn = getConn(dept);
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT employee_id, name, designation, email FROM team_members WHERE is_active=1 AND employee_id != ?")) {
            ps.setString(1, applicantId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                members.add(new TeamMemberRow(
                        rs.getString("employee_id"),
                        rs.getString("name"),
                        rs.getString("designation"),
                        rs.getString("email")));
            }
        } catch (Exception e) {
            log.error("❌ getTeamAvailability FAILED for {}: {}", dept, e.getMessage(), e);
        }

        boolean holiday = nationalHolidayRepository.existsByDate(from);
        List<TeamMemberAvailabilityDto> memberDtos = new ArrayList<>();
        int onLeave = 0;

        for (TeamMemberRow m : members) {
            Employee emp = employeeRepository.findByEmployeeId(m.employeeId()).orElse(null);
            if (emp == null) continue;

            List<LeaveRequest> conflicts =
                    leaveRequestRepository.findOverlappingApprovedLeaves(emp, from, to);

            TeamMemberAvailabilityDto dto;
            if (holiday) {
                dto = TeamMemberAvailabilityDto.builder()
                        .employeeId(m.employeeId()).name(m.name())
                        .designation(m.designation()).email(m.email())
                        .availabilityStatus("ON_HOLIDAY")
                        .conflictingLeaveDates(from + " (National Holiday)")
                        .conflictingLeaveType("NATIONAL HOLIDAY").build();
                onLeave++;
            } else if (!conflicts.isEmpty()) {
                LeaveRequest c = conflicts.get(0);
                dto = TeamMemberAvailabilityDto.builder()
                        .employeeId(m.employeeId()).name(m.name())
                        .designation(m.designation()).email(m.email())
                        .availabilityStatus("ON_LEAVE")
                        .conflictingLeaveDates(c.getFromDate() + " to " + c.getToDate())
                        .conflictingLeaveType(c.getLeaveType().name().replace("_", " ")).build();
                onLeave++;
            } else {
                dto = TeamMemberAvailabilityDto.builder()
                        .employeeId(m.employeeId()).name(m.name())
                        .designation(m.designation()).email(m.email())
                        .availabilityStatus("AVAILABLE").build();
            }
            memberDtos.add(dto);
        }

        int total     = members.size();
        int available = total - onLeave;
        double pct    = total == 0 ? 100.0 : (available * 100.0 / total);
        String risk   = pct >= 75 ? "LOW" : pct >= 50 ? "MEDIUM" : "HIGH";
        String summary = String.format("%s: %d/%d available (%.0f%%). Risk: %s",
                readable(dept), available, total, pct, risk);

        return TeamAvailabilityReport.builder()
                .teamDepartment(dept).teamName(readable(dept))
                .totalMembers(total).availableCount(available).onLeaveCount(onLeave)
                .availabilityPercentage(pct).teamRisk(risk).summary(summary)
                .members(memberDtos).build();
    }

    private record TeamMemberRow(String employeeId, String name, String designation, String email) {}

    private String readable(Department d) {
        return switch (d) {
            case IT_TEAM              -> "IT Team";
            case DESIGN_TEAM          -> "Design Team";
            case PRODUCTION_TEAM      -> "Production Team";
            case SALES_MARKETING_TEAM -> "Sales & Marketing Team";
            case HR_TEAM              -> "HR Team";
            case ACCOUNTS_TEAM        -> "Accounts Team";
            case ADMINISTRATION       -> "Administration";
        };
    }
}