package com.QuantumParadigm.LeaveManagement.Repository;


import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.QuantumParadigm.LeaveManagement.Entity.NationalHoliday;

@Repository
public interface NationalHolidayRepository extends JpaRepository<NationalHoliday, Long> {

    Optional<NationalHoliday> findByDate(LocalDate date);

    List<NationalHoliday> findByYear(Integer year);

    boolean existsByDate(LocalDate date);
}