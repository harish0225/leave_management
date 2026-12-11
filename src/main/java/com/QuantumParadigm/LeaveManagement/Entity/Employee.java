package com.QuantumParadigm.LeaveManagement.Entity;

import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.QuantumParadigm.LeaveManagement.Enums.Department;
import com.QuantumParadigm.LeaveManagement.Enums.Role;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "employees")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Employee {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(name = "employee_id", unique = true, nullable = false)
    private String employeeId;

    // Free-text department label (e.g. "IT Team")
    private String department;

    /**
     * NEW — Enum-based team identifier.
     * Used to route availability queries to the correct team DB.
     * Set this when registering: IT_TEAM / DESIGN_TEAM / PRODUCTION_TEAM /
     * SALES_MARKETING_TEAM / HR_TEAM / ACCOUNTS_TEAM / ADMINISTRATION
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "team_department")
    private Department teamDepartment;

    private String designation;
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(name = "monthly_leave_quota") @Builder.Default
    private Integer monthlyLeaveQuota = 1;

    @Column(name = "leaves_used_this_month") @Builder.Default
    private Integer leavesUsedThisMonth = 0;

    @Column(name = "leave_quota_month")
    private Integer leaveQuotaMonth;

    @Column(name = "leave_quota_year")
    private Integer leaveQuotaYear;

    @Column(name = "is_active") @Builder.Default
    private Boolean isActive = true;

    @CreationTimestamp @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "employee", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @ToString.Exclude @EqualsAndHashCode.Exclude
    private List<LeaveRequest> leaveRequests;

    @OneToOne(mappedBy = "employee", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @ToString.Exclude @EqualsAndHashCode.Exclude
    private LeaveBalance leaveBalance;
}
