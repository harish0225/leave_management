package com.QuantumParadigm.LeaveManagement.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.QuantumParadigm.LeaveManagement.Entity.Employee;
import com.QuantumParadigm.LeaveManagement.Enums.Department;
import com.QuantumParadigm.LeaveManagement.Enums.Role;
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    Optional<Employee> findByEmail(String email);
    Optional<Employee> findByEmployeeId(String employeeId);
    List<Employee> findByRole(Role role);
    List<Employee> findByTeamDepartmentAndIsActiveTrue(Department teamDepartment);
    boolean existsByEmail(String email);
    boolean existsByEmployeeId(String employeeId);
}