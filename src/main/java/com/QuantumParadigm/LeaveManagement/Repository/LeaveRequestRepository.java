//package com.QuantumParadigm.LeaveManagement.Repository;
//
//import java.time.LocalDate;
//import java.util.List;
//import java.util.Optional;
//
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
//import org.springframework.stereotype.Repository;
//
//import com.QuantumParadigm.LeaveManagement.Entity.Employee;
//import com.QuantumParadigm.LeaveManagement.Entity.LeaveRequest;
//import com.QuantumParadigm.LeaveManagement.Enums.LeaveStatus;
//
//@Repository
//public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
//
//    List<LeaveRequest> findByEmployee(Employee employee);
//    List<LeaveRequest> findByStatus(LeaveStatus status);
//    List<LeaveRequest> findByEmployeeAndStatus(Employee employee, LeaveStatus status);
//    Optional<LeaveRequest> findByEmailToken(String emailToken);
//    List<LeaveRequest> findByEmployeeOrderByCreatedAtDesc(Employee employee);
//
//    @Query("SELECT COUNT(lr) FROM LeaveRequest lr WHERE lr.employee = :employee " +
//           "AND MONTH(lr.fromDate) = :month AND YEAR(lr.fromDate) = :year " +
//           "AND lr.status IN ('HR_APPROVED','ADMIN_APPROVED')")
//    long countApprovedLeavesInMonth(@Param("employee") Employee employee,
//                                    @Param("month") int month, @Param("year") int year);
//
//    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.employee = :employee " +
//           "AND lr.status NOT IN ('HR_REJECTED','ADMIN_REJECTED') " +
//           "AND (lr.fromDate <= :toDate AND lr.toDate >= :fromDate)")
//    List<LeaveRequest> findOverlappingLeaves(@Param("employee") Employee employee,
//                                              @Param("fromDate") LocalDate fromDate,
//                                              @Param("toDate") LocalDate toDate);
//
//    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.employee = :employee " +
//           "AND lr.status IN ('HR_APPROVED','ADMIN_APPROVED') " +
//           "AND (lr.fromDate <= :toDate AND lr.toDate >= :fromDate)")
//    List<LeaveRequest> findOverlappingApprovedLeaves(@Param("employee") Employee employee,
//                                                      @Param("fromDate") LocalDate fromDate,
//                                                      @Param("toDate") LocalDate toDate);
//
//    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.status = 'PENDING' ORDER BY lr.createdAt ASC")
//    List<LeaveRequest> findAllPendingRequests();
//
//    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.status = 'HR_APPROVED' ORDER BY lr.hrActionAt ASC")
//    List<LeaveRequest> findAllHrApprovedRequests();
//}
//
//
//



//for calender

package com.QuantumParadigm.LeaveManagement.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.QuantumParadigm.LeaveManagement.Entity.Employee;
import com.QuantumParadigm.LeaveManagement.Entity.LeaveRequest;
import com.QuantumParadigm.LeaveManagement.Enums.LeaveStatus;

@Repository
public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    List<LeaveRequest> findByEmployee(Employee employee);
    List<LeaveRequest> findByStatus(LeaveStatus status);
    List<LeaveRequest> findByEmployeeAndStatus(Employee employee, LeaveStatus status);
    Optional<LeaveRequest> findByEmailToken(String emailToken);
    List<LeaveRequest> findByEmployeeOrderByCreatedAtDesc(Employee employee);

    @Query("SELECT COUNT(lr) FROM LeaveRequest lr WHERE lr.employee = :employee " +
           "AND MONTH(lr.fromDate) = :month AND YEAR(lr.fromDate) = :year " +
           "AND lr.status IN ('HR_APPROVED','ADMIN_APPROVED')")
    long countApprovedLeavesInMonth(@Param("employee") Employee employee,
                                    @Param("month") int month, @Param("year") int year);

    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.employee = :employee " +
           "AND lr.status NOT IN ('HR_REJECTED','ADMIN_REJECTED') " +
           "AND (lr.fromDate <= :toDate AND lr.toDate >= :fromDate)")
    List<LeaveRequest> findOverlappingLeaves(@Param("employee") Employee employee,
                                              @Param("fromDate") LocalDate fromDate,
                                              @Param("toDate") LocalDate toDate);

    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.employee = :employee " +
           "AND lr.status IN ('HR_APPROVED','ADMIN_APPROVED') " +
           "AND (lr.fromDate <= :toDate AND lr.toDate >= :fromDate)")
    List<LeaveRequest> findOverlappingApprovedLeaves(@Param("employee") Employee employee,
                                                      @Param("fromDate") LocalDate fromDate,
                                                      @Param("toDate") LocalDate toDate);

    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.status = 'PENDING' ORDER BY lr.createdAt ASC")
    List<LeaveRequest> findAllPendingRequests();

    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.status = 'HR_APPROVED' ORDER BY lr.hrActionAt ASC")
    List<LeaveRequest> findAllHrApprovedRequests();

    // ── Calendar queries ────────────────────────────────────────────────
    // All non-rejected leaves overlapping a given month, for a specific department
    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.employee.teamDepartment = :department " +
           "AND lr.status NOT IN ('HR_REJECTED','ADMIN_REJECTED') " +
           "AND lr.fromDate <= :monthEnd AND lr.toDate >= :monthStart")
    List<LeaveRequest> findCalendarLeavesByDepartment(@Param("department") com.QuantumParadigm.LeaveManagement.Enums.Department department,
                                                        @Param("monthStart") LocalDate monthStart,
                                                        @Param("monthEnd") LocalDate monthEnd);

    // All non-rejected leaves overlapping a given month, company-wide
    @Query("SELECT lr FROM LeaveRequest lr WHERE lr.status NOT IN ('HR_REJECTED','ADMIN_REJECTED') " +
           "AND lr.fromDate <= :monthEnd AND lr.toDate >= :monthStart")
    List<LeaveRequest> findCalendarLeavesAll(@Param("monthStart") LocalDate monthStart,
                                              @Param("monthEnd") LocalDate monthEnd);
}