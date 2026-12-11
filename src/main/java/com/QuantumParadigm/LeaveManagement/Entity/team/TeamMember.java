package com.QuantumParadigm.LeaveManagement.Entity.team;

import java.time.LocalDateTime;

import org.hibernate.annotations.UpdateTimestamp;

import com.QuantumParadigm.LeaveManagement.Enums.Department;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "team_members")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class TeamMember {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_id", unique = true, nullable = false)
    private String employeeId;

    @Column(nullable = false) private String name;
    private String designation;
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(name = "team_department")
    private Department teamDepartment;

    @Column(name = "is_active") @Builder.Default
    private Boolean isActive = true;

    @UpdateTimestamp @Column(name = "last_synced")
    private LocalDateTime lastSynced;
}
