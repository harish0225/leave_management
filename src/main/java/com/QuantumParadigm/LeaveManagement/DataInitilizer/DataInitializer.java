package com.QuantumParadigm.LeaveManagement.DataInitilizer;

import java.time.LocalDate;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.QuantumParadigm.LeaveManagement.Entity.Employee;
import com.QuantumParadigm.LeaveManagement.Entity.LeaveBalance;
import com.QuantumParadigm.LeaveManagement.Entity.NationalHoliday;
import com.QuantumParadigm.LeaveManagement.Enums.Department;
import com.QuantumParadigm.LeaveManagement.Enums.Role;
import com.QuantumParadigm.LeaveManagement.Repository.EmployeeRepository;
import com.QuantumParadigm.LeaveManagement.Repository.LeaveBalanceRepository;
import com.QuantumParadigm.LeaveManagement.Repository.NationalHolidayRepository;
import com.QuantumParadigm.LeaveManagement.Service.TeamAvailabilityService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final EmployeeRepository        employeeRepo;
    private final LeaveBalanceRepository    leaveBalanceRepo;
    private final NationalHolidayRepository holidayRepo;
    private final PasswordEncoder           encoder;
    private final TeamAvailabilityService   teamAvailabilityService;

    @Override
    public void run(String... args) {
        seedUsers();
        seedHolidays();
    }

    private void seedUsers() {
        // ── ADMIN ────────────────────────────────────────────────────────────
        if (!employeeRepo.existsByEmail("manojkumarvcmanojkumarvc9@gmail.com")) {
            save(Employee.builder()
                    .name("System Admin").email("manojkumarvcmanaojkumarvc9@gmail.com")
                    .password(encoder.encode("Admin@123")).employeeId("ADMIN001")
                    .department("Administration").teamDepartment(Department.ADMINISTRATION)
                    .designation("System Administrator").role(Role.ADMIN)
                    .monthlyLeaveQuota(1).leavesUsedThisMonth(0)
                    .leaveQuotaMonth(LocalDate.now().getMonthValue())
                    .leaveQuotaYear(LocalDate.now().getYear()).build(), false);
            log.info("✅ manojkumarvcmanaojkumarvc9@gmail.com / Admin@123");
        }

        // ── HR ───────────────────────────────────────────────────────────────
        if (!employeeRepo.existsByEmail("harishts8459@gmail.com")) {
            Employee e = save(Employee.builder()
                    .name("HR Manager").email("harishts8459@gmail.com")
                    .password(encoder.encode("Hr@123456")).employeeId("HR001")
                    .department("HR Team").teamDepartment(Department.HR_TEAM)
                    .designation("HR Manager").role(Role.HR)
                    .monthlyLeaveQuota(1).leavesUsedThisMonth(0)
                    .leaveQuotaMonth(LocalDate.now().getMonthValue())
                    .leaveQuotaYear(LocalDate.now().getYear()).build(), true);
            log.info("✅ HR: harishts8459@gmail.com / Hr@123456");
        }

        // ── IT Team ──────────────────────────────────────────────────────────
        // These 4 employees MUST match exactly what is in leave_it_db.team_members
        if (!employeeRepo.existsByEmail("john.doe@company.com")) {
            save(Employee.builder()
                    .name("John Doe").email("john.doe@company.com")
                    .password(encoder.encode("Emp@123456")).employeeId("EMP001")
                    .department("IT Team").teamDepartment(Department.IT_TEAM)
                    .designation("Software Engineer").role(Role.EMPLOYEE)
                    .monthlyLeaveQuota(1).leavesUsedThisMonth(0)
                    .leaveQuotaMonth(LocalDate.now().getMonthValue())
                    .leaveQuotaYear(LocalDate.now().getYear()).build(), true);
            log.info("✅ IT EMP001: john.doe@company.com / Emp@123456");
        }

        if (!employeeRepo.existsByEmail("jane.smith@company.com")) {
            save(Employee.builder()
                    .name("Jane Smith").email("jane.smith@company.com")
                    .password(encoder.encode("Emp@123456")).employeeId("EMP002")
                    .department("IT Team").teamDepartment(Department.IT_TEAM)
                    .designation("Frontend Developer").role(Role.EMPLOYEE)
                    .monthlyLeaveQuota(1).leavesUsedThisMonth(0)
                    .leaveQuotaMonth(LocalDate.now().getMonthValue())
                    .leaveQuotaYear(LocalDate.now().getYear()).build(), true);
            log.info("✅ IT EMP002: jane.smith@company.com / Emp@123456");
        }

        if (!employeeRepo.existsByEmail("michael.brown@company.com")) {
            save(Employee.builder()
                    .name("Michael Brown").email("michael.brown@company.com")
                    .password(encoder.encode("Emp@123456")).employeeId("EMP003")
                    .department("IT Team").teamDepartment(Department.IT_TEAM)
                    .designation("Backend Developer").role(Role.EMPLOYEE)
                    .monthlyLeaveQuota(1).leavesUsedThisMonth(0)
                    .leaveQuotaMonth(LocalDate.now().getMonthValue())
                    .leaveQuotaYear(LocalDate.now().getYear()).build(), true);
            log.info("✅ IT EMP003: michael.brown@company.com / Emp@123456");
        }

        if (!employeeRepo.existsByEmail("sarah.wilson@company.com")) {
            save(Employee.builder()
                    .name("Sarah Wilson").email("sarah.wilson@company.com")
                    .password(encoder.encode("Emp@123456")).employeeId("EMP004")
                    .department("IT Team").teamDepartment(Department.IT_TEAM)
                    .designation("QA Engineer").role(Role.EMPLOYEE)
                    .monthlyLeaveQuota(1).leavesUsedThisMonth(0)
                    .leaveQuotaMonth(LocalDate.now().getMonthValue())
                    .leaveQuotaYear(LocalDate.now().getYear()).build(), true);
            log.info("✅ IT EMP004: sarah.wilson@company.com / Emp@123456");
        }

        // ── Design Team ──────────────────────────────────────────────────────
        if (!employeeRepo.existsByEmail("bob@company.com")) {
            save(Employee.builder()
                    .name("Bob Wilson").email("bob@company.com")
                    .password(encoder.encode("Emp@123456")).employeeId("EMP005")
                    .department("Design Team").teamDepartment(Department.DESIGN_TEAM)
                    .designation("UI/UX Designer").role(Role.EMPLOYEE)
                    .monthlyLeaveQuota(1).leavesUsedThisMonth(0)
                    .leaveQuotaMonth(LocalDate.now().getMonthValue())
                    .leaveQuotaYear(LocalDate.now().getYear()).build(), true);
            log.info("✅ Design EMP005: bob@company.com / Emp@123456");
        }

        // ── Sales & Marketing Team ───────────────────────────────────────────
        if (!employeeRepo.existsByEmail("sara@company.com")) {
            save(Employee.builder()
                    .name("Sara Jones").email("sara@company.com")
                    .password(encoder.encode("Emp@123456")).employeeId("EMP006")
                    .department("Sales & Marketing Team").teamDepartment(Department.SALES_MARKETING_TEAM)
                    .designation("Sales Executive").role(Role.EMPLOYEE)
                    .monthlyLeaveQuota(1).leavesUsedThisMonth(0)
                    .leaveQuotaMonth(LocalDate.now().getMonthValue())
                    .leaveQuotaYear(LocalDate.now().getYear()).build(), true);
            log.info("✅ Sales EMP006: sara@company.com / Emp@123456");
        }

        // ── Accounts Team ────────────────────────────────────────────────────
        if (!employeeRepo.existsByEmail("raj@company.com")) {
            save(Employee.builder()
                    .name("Raj Kumar").email("raj@company.com")
                    .password(encoder.encode("Emp@123456")).employeeId("EMP007")
                    .department("Accounts Team").teamDepartment(Department.ACCOUNTS_TEAM)
                    .designation("Accountant").role(Role.EMPLOYEE)
                    .monthlyLeaveQuota(1).leavesUsedThisMonth(0)
                    .leaveQuotaMonth(LocalDate.now().getMonthValue())
                    .leaveQuotaYear(LocalDate.now().getYear()).build(), true);
            log.info("✅ Accounts EMP007: raj@company.com / Emp@123456");
        }
    }

    /**
     * Save employee + leave balance, and optionally sync to team DB.
     */
    private Employee save(Employee emp, boolean syncToTeamDb) {
        emp = employeeRepo.save(emp);
        leaveBalanceRepo.save(LeaveBalance.builder()
                .employee(emp).monthlyQuota(1)
                .takenThisMonth(0).totalTakenThisYear(0).holidaysAvailed(0)
                .trackingMonth(LocalDate.now().getMonthValue())
                .trackingYear(LocalDate.now().getYear()).build());
        if (syncToTeamDb) {
            teamAvailabilityService.syncEmployeeToTeamDb(emp);
        }
        return emp;
    }

    private void seedHolidays() {
        List<NationalHoliday> list = List.of(
            NationalHoliday.builder().occasion("Makara Sankranthi").date(LocalDate.of(2026,1,15)).dayOfWeek("Thursday").year(2026).build(),
            NationalHoliday.builder().occasion("Republic Day").date(LocalDate.of(2026,1,26)).dayOfWeek("Monday").year(2026).build(),
            NationalHoliday.builder().occasion("Ugadi").date(LocalDate.of(2026,3,19)).dayOfWeek("Thursday").year(2026).build(),
            NationalHoliday.builder().occasion("May Day").date(LocalDate.of(2026,5,1)).dayOfWeek("Friday").year(2026).build(),
            NationalHoliday.builder().occasion("Independence Day").date(LocalDate.of(2026,8,15)).dayOfWeek("Saturday").year(2026).build(),
            NationalHoliday.builder().occasion("Ganesh Chaturthi").date(LocalDate.of(2026,9,14)).dayOfWeek("Monday").year(2026).build(),
            NationalHoliday.builder().occasion("Gandhi Jayanti").date(LocalDate.of(2026,10,2)).dayOfWeek("Friday").year(2026).build(),
            NationalHoliday.builder().occasion("Ayudha Pooja").date(LocalDate.of(2026,10,20)).dayOfWeek("Tuesday").year(2026).build(),
            NationalHoliday.builder().occasion("Dussehra").date(LocalDate.of(2026,10,21)).dayOfWeek("Wednesday").year(2026).build(),
            NationalHoliday.builder().occasion("Deepavali").date(LocalDate.of(2026,11,10)).dayOfWeek("Tuesday").year(2026).build(),
            NationalHoliday.builder().occasion("Christmas Day").date(LocalDate.of(2026,12,25)).dayOfWeek("Friday").year(2026).build()
        );
        for (NationalHoliday h : list) {
            if (!holidayRepo.existsByDate(h.getDate())) {
                holidayRepo.save(h);
                log.info("✅ Holiday: {} - {}", h.getOccasion(), h.getDate());
            }
        }
    }
}