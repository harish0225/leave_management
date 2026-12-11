package com.QuantumParadigm.LeaveManagement.Entity;


import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Entity
@Table(name = "national_holidays")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class NationalHoliday {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) 
    private String occasion;
    @Column(nullable = false, unique = true) 
    private LocalDate date;
    @Column(name = "day_of_week") 
    private String dayOfWeek;
    private Integer year;
}