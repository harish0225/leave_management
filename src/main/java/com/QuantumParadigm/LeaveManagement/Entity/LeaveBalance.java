package com.QuantumParadigm.LeaveManagement.Entity;


import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "leave_balance")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class LeaveBalance {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", nullable = false)
    @ToString.Exclude @EqualsAndHashCode.Exclude
    private Employee employee;

    @Column(name = "monthly_quota") @Builder.Default 
    private Integer monthlyQuota = 1;
    @Column(name = "taken_this_month") @Builder.Default
    private Integer takenThisMonth = 0;
    @Column(name = "total_taken_this_year") @Builder.Default 
    private Integer totalTakenThisYear = 0;
    @Column(name = "holidays_availed") @Builder.Default
    private Integer holidaysAvailed = 0;
    @Column(name = "tracking_month") 
    private Integer trackingMonth;
    @Column(name = "tracking_year")  
    private Integer trackingYear;

    @UpdateTimestamp @Column(name = "last_updated")
    private LocalDateTime lastUpdated;
}
