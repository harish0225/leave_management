package com.QuantumParadigm.LeaveManagement.Repository;


import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.QuantumParadigm.LeaveManagement.Entity.Attendence;
import com.QuantumParadigm.LeaveManagement.Entity.Employee;

@Repository
public interface AttendenceRepository extends JpaRepository<Attendence, Long> {

    List<Attendence> findByEmployee(Employee employee);

    Optional<Attendence> findByEmployeeAndDate(Employee employee, LocalDate date);

    List<Attendence> findByEmployeeAndDateBetween(Employee employee, LocalDate from, LocalDate to);
}
