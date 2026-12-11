package com.QuantumParadigm.LeaveManagement.Repository.team;  // ✅ ONLY this, at the very top

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;              // ✅ un-commented

import com.QuantumParadigm.LeaveManagement.Entity.team.TeamMember;

/**
 * Repository for team_members table.
 * Registered with teamEntityManagerFactory via TeamDataSourceConfig.
 * Routing is controlled by TeamDataSourceContext.set(department).
 */
@Repository
public interface TeamMemberRepository extends JpaRepository<TeamMember, Long> {
    List<TeamMember> findByIsActiveTrue();
    Optional<TeamMember> findByEmployeeId(String employeeId);
    boolean existsByEmployeeId(String employeeId);
}