//package com.QuantumParadigm.LeaveManagement.Service;
//
//import java.util.List;
//
//import com.QuantumParadigm.LeaveManagement.DTO.AdminActionRequest;
//import com.QuantumParadigm.LeaveManagement.DTO.HrActionRequest;
//import com.QuantumParadigm.LeaveManagement.DTO.LeaveApplicationRequest;
//import com.QuantumParadigm.LeaveManagement.DTO.LeaveBalanceResponse;
//import com.QuantumParadigm.LeaveManagement.DTO.LeaveResponse;
//import com.QuantumParadigm.LeaveManagement.Entity.Employee;
//
//public interface LeaveService {
//    LeaveResponse applyLeave(LeaveApplicationRequest req, Employee employee);
//    LeaveResponse hrAction(Long leaveId, HrActionRequest req, Employee hr);
//    LeaveResponse adminAction(Long leaveId, AdminActionRequest req, Employee admin);
//    LeaveResponse hrActionByToken(String token, String action);
//    LeaveResponse adminActionByToken(String token, String action);
//    List<LeaveResponse> getAllPendingRequests();
//    List<LeaveResponse> getAllHrApprovedRequests();
//    List<LeaveResponse> getEmployeeLeaveHistory(Employee employee);
//    LeaveResponse getLeaveById(Long id);
//    LeaveBalanceResponse getLeaveBalance(Employee employee);
//    List<LeaveResponse> getAllLeaves();
//}




//for revert logic it is
//package com.QuantumParadigm.LeaveManagement.Service;
//
//import java.util.List;
//
//import com.QuantumParadigm.LeaveManagement.DTO.AdminActionRequest;
//import com.QuantumParadigm.LeaveManagement.DTO.HrActionRequest;
//import com.QuantumParadigm.LeaveManagement.DTO.LeaveApplicationRequest;
//import com.QuantumParadigm.LeaveManagement.DTO.LeaveBalanceResponse;
//import com.QuantumParadigm.LeaveManagement.DTO.LeaveResponse;
//import com.QuantumParadigm.LeaveManagement.Entity.Employee;
//
//public interface LeaveService {
//    LeaveResponse applyLeave(LeaveApplicationRequest req, Employee employee);
//    LeaveResponse hrAction(Long leaveId, HrActionRequest req, Employee hr);
//    LeaveResponse adminAction(Long leaveId, AdminActionRequest req, Employee admin);
//    LeaveResponse hrActionByToken(String token, String action);
//    LeaveResponse adminActionByToken(String token, String action);
//    List<LeaveResponse> getAllPendingRequests();
//    List<LeaveResponse> getAllHrApprovedRequests();
//    List<LeaveResponse> getEmployeeLeaveHistory(Employee employee);
//    LeaveResponse getLeaveById(Long id);
//    LeaveBalanceResponse getLeaveBalance(Employee employee);
//    List<LeaveResponse> getAllLeaves();
//
//    // Admin reverts HR rejection → leave goes back to PENDING so HR can re-decide
//    LeaveResponse revertHrRejection(Long leaveId, String adminReason, Employee admin);
//    LeaveResponse revertHrRejectionByToken(String token);
//}



//for calender

package com.QuantumParadigm.LeaveManagement.Service;

import java.util.List;

import com.QuantumParadigm.LeaveManagement.DTO.AdminActionRequest;
import com.QuantumParadigm.LeaveManagement.DTO.HrActionRequest;
import com.QuantumParadigm.LeaveManagement.DTO.LeaveApplicationRequest;
import com.QuantumParadigm.LeaveManagement.DTO.LeaveBalanceResponse;
import com.QuantumParadigm.LeaveManagement.DTO.LeaveResponse;
import com.QuantumParadigm.LeaveManagement.Entity.Employee;

public interface LeaveService {
    LeaveResponse applyLeave(LeaveApplicationRequest req, Employee employee);
    LeaveResponse hrAction(Long leaveId, HrActionRequest req, Employee hr);
    LeaveResponse adminAction(Long leaveId, AdminActionRequest req, Employee admin);
    LeaveResponse hrActionByToken(String token, String action);
    LeaveResponse adminActionByToken(String token, String action);
    List<LeaveResponse> getAllPendingRequests();
    List<LeaveResponse> getAllHrApprovedRequests();
    List<LeaveResponse> getEmployeeLeaveHistory(Employee employee);
    LeaveResponse getLeaveById(Long id);
    LeaveBalanceResponse getLeaveBalance(Employee employee);
    List<LeaveResponse> getAllLeaves();

    // Admin reverts HR rejection → leave goes back to PENDING so HR can re-decide
    LeaveResponse revertHrRejection(Long leaveId, String adminReason, Employee admin);
    LeaveResponse revertHrRejectionByToken(String token);

    // Team Leave Calendar — month view of who's on leave + holidays
    com.QuantumParadigm.LeaveManagement.DTO.TeamCalendarResponse getTeamCalendar(
            com.QuantumParadigm.LeaveManagement.Enums.Department department, int month, int year);
}

