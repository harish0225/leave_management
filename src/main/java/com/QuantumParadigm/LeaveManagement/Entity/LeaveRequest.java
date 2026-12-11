package com.QuantumParadigm.LeaveManagement.Entity;




import java.time.LocalDate;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.QuantumParadigm.LeaveManagement.Enums.LeaveStatus;
import com.QuantumParadigm.LeaveManagement.Enums.LeaveType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Table(name = "leave_requests")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class LeaveRequest {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "employee_id", nullable = false)
//    @ToString.Exclude @EqualsAndHashCode.Exclude
//    private Employee employee;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "leave_type", nullable = false)
    private LeaveType leaveType;

    @Column(name = "from_date", nullable = false)
    private LocalDate fromDate;

    @Column(name = "to_date", nullable = false)
    private LocalDate toDate;

    @Column(name = "number_of_days")
    private Integer numberOfDays;

    @Column(columnDefinition = "TEXT")
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false) @Builder.Default
    private LeaveStatus status = LeaveStatus.PENDING;

    @Column(name = "hr_comments", columnDefinition = "TEXT")
    private String hrComments;
    @Column(name = "hr_action_by") private String hrActionBy;
    @Column(name = "hr_action_at") private LocalDateTime hrActionAt;

    @Column(name = "admin_comments", columnDefinition = "TEXT")
    private String adminComments;
    @Column(name = "admin_action_by") private String adminActionBy;
    @Column(name = "admin_action_at") private LocalDateTime adminActionAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_score")
    private RiskScore riskScore;

    @Column(name = "analysis_notes", columnDefinition = "TEXT")
    private String analysisNotes;

    @Column(name = "is_national_holiday") @Builder.Default
    private Boolean isNationalHoliday = false;

    @Column(name = "email_token", unique = true)
    private String emailToken;

    @CreationTimestamp @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum RiskScore { LOW, MEDIUM, HIGH }
}
