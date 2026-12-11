//package com.QuantumParadigm.LeaveManagement.Service;
//
//import com.QuantumParadigm.LeaveManagement.DTO.TeamAvailabilityReport;
//import com.QuantumParadigm.LeaveManagement.Entity.Employee;
//import com.QuantumParadigm.LeaveManagement.Entity.LeaveRequest;
//public interface EmailService {
//    void sendLeaveRequestToHR(LeaveRequest lr, Employee hr, TeamAvailabilityReport teamReport);
//    void sendLeaveRequestToAdmin(LeaveRequest lr, Employee admin);
//    void sendLeaveStatusToEmployee(LeaveRequest lr);
//    void sendAdminDecisionToHR(LeaveRequest lr, Employee hr);
//}


package com.QuantumParadigm.LeaveManagement.Service;

import com.QuantumParadigm.LeaveManagement.DTO.TeamAvailabilityReport;
import com.QuantumParadigm.LeaveManagement.Entity.Employee;
import com.QuantumParadigm.LeaveManagement.Entity.LeaveRequest;
public interface EmailService {
    void sendLeaveRequestToHR(LeaveRequest lr, Employee hr, TeamAvailabilityReport teamReport);
    void sendLeaveRequestToAdmin(LeaveRequest lr, Employee admin);
    void sendLeaveStatusToEmployee(LeaveRequest lr);
    void sendAdminDecisionToHR(LeaveRequest lr, Employee hr);
    void sendRevertNotificationToHR(LeaveRequest lr, Employee hr, String adminReason);
    void sendHrRejectionNotifyToAdmin(LeaveRequest lr, Employee admin);
}