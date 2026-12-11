//
//
//
//
//
//package com.QuantumParadigm.LeaveManagement.Service;
//
//
//
//
//import com.QuantumParadigm.LeaveManagement.DTO.TeamAvailabilityReport;
//import com.QuantumParadigm.LeaveManagement.DTO.TeamMemberAvailabilityDto;
//import com.QuantumParadigm.LeaveManagement.Entity.Employee;
//import com.QuantumParadigm.LeaveManagement.Entity.LeaveRequest;
//import com.QuantumParadigm.LeaveManagement.Service.EmailService;
//import jakarta.mail.MessagingException;
//import jakarta.mail.internet.MimeMessage;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.mail.javamail.JavaMailSender;
//import org.springframework.mail.javamail.MimeMessageHelper;
//import org.springframework.scheduling.annotation.Async;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//
//@Service @RequiredArgsConstructor @Slf4j
//public class EmailServiceImpl implements EmailService {
//
//    private final JavaMailSender mailSender;
//
//    @Value("${app.base-url}")          private String baseUrl;
//    @Value("${spring.mail.username}")  private String from;
//
//    // ──────────────────────────────────────────────────────────────────────
//    // EMAIL 1: Employee applies → HR receives full details + team table
//    // ──────────────────────────────────────────────────────────────────────
//    @Async @Override
//    public void sendLeaveRequestToHR(LeaveRequest lr, Employee hr, TeamAvailabilityReport teamReport) {
//        try {
//            MimeMessage msg = mailSender.createMimeMessage();
//            MimeMessageHelper h = new MimeMessageHelper(msg, true, "UTF-8");
//            h.setFrom(from);
//            h.setTo(hr.getEmail());
//            h.setSubject("📋 Leave Request – " + lr.getEmployee().getName()
//                    + " [" + lr.getEmployee().getEmployeeId() + "]");
//
//            String approveUrl = baseUrl + "/api/leave/hr-action?token=" + lr.getEmailToken() + "&action=APPROVE";
//            String rejectUrl  = baseUrl + "/api/leave/hr-action?token=" + lr.getEmailToken() + "&action=REJECT";
//
//            h.setText(buildHREmail(lr, teamReport, approveUrl, rejectUrl), true);
//            mailSender.send(msg);
//            log.info("HR email sent to {}", hr.getEmail());
//        } catch (MessagingException e) { log.error("HR email failed: {}", e.getMessage()); }
//    }
//
//    // ──────────────────────────────────────────────────────────────────────
//    // EMAIL 2: HR approves → Admin receives with HR's comments
//    // ──────────────────────────────────────────────────────────────────────
//    @Async @Override
//    public void sendLeaveRequestToAdmin(LeaveRequest lr, Employee admin) {
//        try {
//            MimeMessage msg = mailSender.createMimeMessage();
//            MimeMessageHelper h = new MimeMessageHelper(msg, true, "UTF-8");
//            h.setFrom(from);
//            h.setTo(admin.getEmail());
//            h.setSubject("⚡ Admin Approval Required – " + lr.getEmployee().getName());
//
//            String approveUrl = baseUrl + "/api/leave/admin-action?token=" + lr.getEmailToken() + "&action=APPROVE";
//            String rejectUrl  = baseUrl + "/api/leave/admin-action?token=" + lr.getEmailToken() + "&action=REJECT";
//
//            h.setText(buildAdminEmail(lr, approveUrl, rejectUrl), true);
//            mailSender.send(msg);
//            log.info("Admin email sent to {}", admin.getEmail());
//        } catch (MessagingException e) { log.error("Admin email failed: {}", e.getMessage()); }
//    }
//
//    // ──────────────────────────────────────────────────────────────────────
//    // EMAIL 3: Final decision → Employee
//    // ──────────────────────────────────────────────────────────────────────
//    @Async
//    @Override
//    public void sendLeaveStatusToEmployee(LeaveRequest lr) {
//        try {
//            MimeMessage msg = mailSender.createMimeMessage();
//            MimeMessageHelper h = new MimeMessageHelper(msg, true, "UTF-8");
//
//            h.setFrom(from);
//            h.setTo(lr.getEmployee().getEmail());
//
//            boolean approved = lr.getStatus().name().contains("APPROVED");
//
//            switch (lr.getStatus()) {
//
//                case HR_REJECTED ->
//                    h.setSubject("❌ Leave Rejected By HR");
//
//                case ADMIN_APPROVED ->
//                    h.setSubject("✅ Leave Approved By Admin");
//
//                case ADMIN_REJECTED ->
//                    h.setSubject("❌ Leave Rejected By Admin");
//
//                default ->
//                    h.setSubject("Leave Status Update");
//            }
//
//            h.setText(buildEmployeeEmail(lr, approved), true);
//
//System.out.println("========== EMPLOYEE MAIL DEBUG ==========");
//System.out.println("Employee Name : " + lr.getEmployee().getName());
//System.out.println("Employee Email: " + lr.getEmployee().getEmail());
//System.out.println("Leave Status  : " + lr.getStatus());
//System.out.println("========================================");
//
//            mailSender.send(msg);
//
//            log.info("Status email sent to {}", lr.getEmployee().getEmail());
//
//        } catch (MessagingException e) {
//            log.error("Employee email failed: {}", e.getMessage());
//        }
//    }
//
//    // ──────────────────────────────────────────────────────────────────────
//    // EMAIL 4: Admin decision → HR informed
//    // ──────────────────────────────────────────────────────────────────────
//    @Async @Override
//    public void sendAdminDecisionToHR(LeaveRequest lr, Employee hr) {
//        try {
//            MimeMessage msg = mailSender.createMimeMessage();
//            MimeMessageHelper h = new MimeMessageHelper(msg, true, "UTF-8");
//            h.setFrom(from);
//            h.setTo(hr.getEmail());
//            h.setSubject("🔔 Admin Final Decision – " + lr.getEmployee().getName());
//            h.setText(buildHRNotifyEmail(lr), true);
//            mailSender.send(msg);
//        } catch (MessagingException e) { log.error("HR notify email failed: {}", e.getMessage()); }
//    }
//
//    // ══════════════════════════════════════════════════════════════════════
//    // HTML TEMPLATE BUILDERS
//    // ══════════════════════════════════════════════════════════════════════
//
//    private String buildHREmail(LeaveRequest lr, TeamAvailabilityReport report,
//                                String approveUrl, String rejectUrl) {
//        Employee e = lr.getEmployee();
//        StringBuilder sb = new StringBuilder();
//        sb.append("<!DOCTYPE html><html><body style='font-family:Arial,sans-serif;background:#f0f4f8;margin:0;padding:20px'>");
//        sb.append("<div style='max-width:650px;margin:auto;background:#fff;border-radius:12px;overflow:hidden;box-shadow:0 4px 15px rgba(0,0,0,.1)'>");
//
//        // Header
//        sb.append("<div style='background:linear-gradient(135deg,#1e3a5f,#2196F3);color:#fff;padding:25px 30px'>");
//        sb.append("<h2 style='margin:0;font-size:22px'>📋 New Leave Request</h2>");
//        sb.append("<p style='margin:5px 0 0;opacity:.85;font-size:13px'>Action required from HR</p></div>");
//
//        // Employee details table
//        sb.append("<div style='padding:25px 30px'>");
//        sb.append("<h3 style='color:#1e3a5f;border-bottom:2px solid #e3e8f0;padding-bottom:8px'>Employee Details</h3>");
//        sb.append("<table style='width:100%;border-collapse:collapse'>");
//        row(sb, "Employee", e.getName() + " (" + e.getEmployeeId() + ")");
//        row(sb, "Department", e.getDepartment() != null ? e.getDepartment() : "-");
//        row(sb, "Designation", e.getDesignation() != null ? e.getDesignation() : "-");
//        row(sb, "Email", e.getEmail());
//        sb.append("</table>");
//
//        // Leave details
//        sb.append("<h3 style='color:#1e3a5f;border-bottom:2px solid #e3e8f0;padding-bottom:8px;margin-top:20px'>Leave Details</h3>");
//        sb.append("<table style='width:100%;border-collapse:collapse'>");
//        row(sb, "Leave Type", lr.getLeaveType().name().replace("_"," "));
//        row(sb, "From",       lr.getFromDate().toString());
//        row(sb, "To",         lr.getToDate().toString());
//        row(sb, "Days",       lr.getNumberOfDays() + " day(s)");
//        row(sb, "Reason",     lr.getReason());
//        row(sb, "Risk Score", badge(lr.getRiskScore()));
//        row(sb, "Analysis",   lr.getAnalysisNotes() != null ? lr.getAnalysisNotes() : "-");
//        sb.append("</table>");
//
//        // Team availability table
//        if (report != null && report.getMembers() != null && !report.getMembers().isEmpty()) {
//            String riskColor = "HIGH".equals(report.getTeamRisk()) ? "#f44336"
//                             : "MEDIUM".equals(report.getTeamRisk()) ? "#FF9800" : "#4CAF50";
//
//            sb.append("<h3 style='color:#1e3a5f;border-bottom:2px solid #e3e8f0;padding-bottom:8px;margin-top:20px'>")
//              .append("👥 Team Availability — ").append(report.getTeamName()).append("</h3>");
//            sb.append("<div style='background:#f9fbfd;border-left:4px solid ").append(riskColor)
//              .append(";padding:10px 15px;border-radius:4px;margin-bottom:12px'>")
//              .append("<strong>").append(report.getSummary()).append("</strong></div>");
//
//            sb.append("<table style='width:100%;border-collapse:collapse;font-size:13px'>");
//            sb.append("<tr style='background:#1e3a5f;color:#fff'>")
//              .append("<th style='padding:8px 10px;text-align:left'>Name</th>")
//              .append("<th style='padding:8px 10px;text-align:left'>Designation</th>")
//              .append("<th style='padding:8px 10px;text-align:left'>Status</th>")
//              .append("<th style='padding:8px 10px;text-align:left'>Conflict Dates</th></tr>");
//
//            boolean alt = false;
//            for (TeamMemberAvailabilityDto m : report.getMembers()) {
//                String bg = alt ? "#f5f7fa" : "#fff";
//                String statusColor = "AVAILABLE".equals(m.getAvailabilityStatus()) ? "#4CAF50"
//                        : "ON_HOLIDAY".equals(m.getAvailabilityStatus()) ? "#9C27B0" : "#f44336";
//                sb.append("<tr style='background:").append(bg).append("'>")
//                  .append("<td style='padding:7px 10px'>").append(m.getName()).append("</td>")
//                  .append("<td style='padding:7px 10px'>").append(nvl(m.getDesignation())).append("</td>")
//                  .append("<td style='padding:7px 10px'><span style='color:#fff;background:")
//                  .append(statusColor).append(";padding:2px 8px;border-radius:10px;font-size:12px'>")
//                  .append(m.getAvailabilityStatus()).append("</span></td>")
//                  .append("<td style='padding:7px 10px'>").append(nvl(m.getConflictingLeaveDates())).append("</td>")
//                  .append("</tr>");
//                alt = !alt;
//            }
//            sb.append("</table>");
//        }
//
//        // Approve / Reject buttons
//        sb.append("<div style='text-align:center;margin:30px 0'>");
//        sb.append("<a href='").append(approveUrl).append("' style='background:#4CAF50;color:#fff;padding:13px 35px;")
//          .append("text-decoration:none;border-radius:6px;margin:8px;display:inline-block;font-size:15px;font-weight:bold'>")
//          .append("✅ APPROVE</a>");
//        sb.append("<a href='").append(rejectUrl).append("' style='background:#f44336;color:#fff;padding:13px 35px;")
//          .append("text-decoration:none;border-radius:6px;margin:8px;display:inline-block;font-size:15px;font-weight:bold'>")
//          .append("❌ REJECT</a></div>");
//
//        sb.append("<p style='color:#999;font-size:11px;text-align:center'>")
//          .append("You can also use the Postman API with your token for actions with detailed comments.</p>");
//        sb.append("</div></div></body></html>");
//        return sb.toString();
//    }
//
//    private String buildAdminEmail(LeaveRequest lr, String approveUrl, String rejectUrl) {
//        Employee e = lr.getEmployee();
//        StringBuilder sb = new StringBuilder();
//        sb.append("<!DOCTYPE html><html><body style='font-family:Arial;background:#f0f4f8;padding:20px'>");
//        sb.append("<div style='max-width:650px;margin:auto;background:#fff;border-radius:12px;overflow:hidden;box-shadow:0 4px 15px rgba(0,0,0,.1)'>");
//        sb.append("<div style='background:linear-gradient(135deg,#FF6F00,#FF9800);color:#fff;padding:25px 30px'>");
//        sb.append("<h2 style='margin:0'>⚡ Final Approval Required</h2>");
//        sb.append("<p style='margin:5px 0 0;opacity:.85;font-size:13px'>HR has approved — your sign-off is needed</p></div>");
//        sb.append("<div style='padding:25px 30px'>");
//        sb.append("<table style='width:100%;border-collapse:collapse'>");
//        row(sb, "Employee",      e.getName() + " (" + e.getEmployeeId() + ")");
//        row(sb, "Department",    nvl(e.getDepartment()));
//        row(sb, "Leave Type",    lr.getLeaveType().name().replace("_"," "));
//        row(sb, "Dates",         lr.getFromDate() + " to " + lr.getToDate());
//        row(sb, "Days",          lr.getNumberOfDays() + "");
//        row(sb, "Reason",        lr.getReason());
//        row(sb, "HR Approved By",nvl(lr.getHrActionBy()));
//        row(sb, "HR Comments",   nvl(lr.getHrComments()));
//        sb.append("</table>");
//        sb.append("<div style='text-align:center;margin:30px 0'>");
//        sb.append("<a href='").append(approveUrl)
//          .append("' style='background:#4CAF50;color:#fff;padding:13px 35px;text-decoration:none;border-radius:6px;margin:8px;display:inline-block;font-size:15px;font-weight:bold'>✅ FINAL APPROVE</a>");
//        sb.append("<a href='").append(rejectUrl)
//          .append("' style='background:#f44336;color:#fff;padding:13px 35px;text-decoration:none;border-radius:6px;margin:8px;display:inline-block;font-size:15px;font-weight:bold'>❌ FINAL REJECT</a></div>");
//        sb.append("</div></div></body></html>");
//        return sb.toString();
//    }
//
//    private String buildEmployeeEmail(LeaveRequest lr, boolean approved) {
//
//        String title;
//        String color;
//        String comments;
//
//        switch (lr.getStatus()) {
//
//            case HR_REJECTED:
//                title = "Leave Rejected By HR";
//                color = "#f44336";
//                comments = lr.getHrComments();
//                break;
//
//            case ADMIN_APPROVED:
//                title = "Leave Approved By Admin";
//                color = "#4CAF50";
//                comments = lr.getAdminComments();
//                break;
//
//            case ADMIN_REJECTED:
//                title = "Leave Rejected By Admin";
//                color = "#f44336";
//                comments = lr.getAdminComments();
//                break;
//
//            default:
//                title = approved
//                        ? "Leave Approved"
//                        : "Leave Rejected";
//
//                color = approved
//                        ? "#4CAF50"
//                        : "#f44336";
//
//                comments = lr.getHrComments();
//        }
//
//        StringBuilder sb = new StringBuilder();
//
//        sb.append("<html><body style='font-family:Arial'>");
//
//        sb.append("<h2 style='color:")
//          .append(color)
//          .append("'>")
//          .append(title)
//          .append("</h2>");
//
//        sb.append("<p>Hello ")
//          .append(lr.getEmployee().getName())
//          .append(",</p>");
//
//        sb.append("<table border='1' cellpadding='8'>");
//
//        row(sb, "Employee ID",
//                lr.getEmployee().getEmployeeId());
//
//        row(sb, "Leave Type",
//                lr.getLeaveType().name());
//
//        row(sb, "From Date",
//                lr.getFromDate().toString());
//
//        row(sb, "To Date",
//                lr.getToDate().toString());
//
//        row(sb, "Status",
//                lr.getStatus().name());
//
//        row(sb, "Comments",
//                comments);
//
//        sb.append("</table>");
//
//        sb.append("<br>");
//
//        sb.append("<p>Regards,<br>")
//          .append("Leave Management System</p>");
//
//        sb.append("</body></html>");
//
//        return sb.toString();
//    }
//
//    private String buildHRNotifyEmail(LeaveRequest lr) {
//        boolean approved = lr.getStatus().name().contains("APPROVED");
//        String color = approved ? "#4CAF50" : "#f44336";
//        StringBuilder sb = new StringBuilder();
//        sb.append("<!DOCTYPE html><html><body style='font-family:Arial;background:#f0f4f8;padding:20px'>");
//        sb.append("<div style='max-width:600px;margin:auto;background:#fff;border-radius:12px;overflow:hidden;box-shadow:0 4px 15px rgba(0,0,0,.1)'>");
//        sb.append("<div style='background:").append(color).append(";color:#fff;padding:20px 30px'>");
//        sb.append("<h2 style='margin:0'>Admin Final Decision: ")
//          .append(approved ? "APPROVED ✅" : "REJECTED ❌").append("</h2></div>");
//        sb.append("<div style='padding:25px 30px'><table style='width:100%;border-collapse:collapse'>");
//        row(sb, "Employee",      lr.getEmployee().getName() + " (" + lr.getEmployee().getEmployeeId() + ")");
//        row(sb, "Leave Type",    lr.getLeaveType().name().replace("_"," "));
//        row(sb, "Dates",         lr.getFromDate() + " to " + lr.getToDate());
//        row(sb, "Status",        lr.getStatus().name());
//        row(sb, "Admin",         nvl(lr.getAdminActionBy()));
//        row(sb, "Admin Comments",nvl(lr.getAdminComments()));
//        sb.append("</table></div></div></body></html>");
//        return sb.toString();
//    }
//
//    // ── HTML helpers ──────────────────────────────────────────────────────
//    private void row(StringBuilder sb, String label, String value) {
//        sb.append("<tr><td style='padding:8px 10px;font-weight:bold;color:#555;width:38%;border-bottom:1px solid #eee'>")
//          .append(label).append("</td><td style='padding:8px 10px;border-bottom:1px solid #eee'>")
//          .append(value != null ? value : "-").append("</td></tr>");
//    }
//    private String badge(LeaveRequest.RiskScore score) {
//        if (score == null) return "-";
//        String c = switch(score){ case LOW -> "#4CAF50"; case MEDIUM -> "#FF9800"; case HIGH -> "#f44336"; };
//        return "<span style='background:"+c+";color:#fff;padding:2px 10px;border-radius:10px;font-size:12px'>"+score.name()+"</span>";
//    }
//    private String nvl(String s) { return s != null ? s : "-"; }
//}












package com.QuantumParadigm.LeaveManagement.Service;

import com.QuantumParadigm.LeaveManagement.DTO.TeamAvailabilityReport;
import com.QuantumParadigm.LeaveManagement.DTO.TeamMemberAvailabilityDto;
import com.QuantumParadigm.LeaveManagement.Entity.Employee;
import com.QuantumParadigm.LeaveManagement.Entity.LeaveRequest;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor @Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.base-url}")          private String baseUrl;
    @Value("${spring.mail.username}")  private String from;

    // ──────────────────────────────────────────────────────────────────────
    // EMAIL 1: Employee applies → HR receives full details + team table
    // ──────────────────────────────────────────────────────────────────────
    @Async @Override
    public void sendLeaveRequestToHR(LeaveRequest lr, Employee hr, TeamAvailabilityReport teamReport) {
        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper h = new MimeMessageHelper(msg, true, "UTF-8");
            h.setFrom(from);
            h.setTo(hr.getEmail());
            h.setSubject("📋 Leave Request – " + lr.getEmployee().getName()
                    + " [" + lr.getEmployee().getEmployeeId() + "]");

            String approveUrl = baseUrl + "/api/leave/hr-action?token=" + lr.getEmailToken() + "&action=APPROVE";
            String rejectUrl  = baseUrl + "/api/leave/hr-action?token=" + lr.getEmailToken() + "&action=REJECT";

            h.setText(buildHREmail(lr, teamReport, approveUrl, rejectUrl), true);
            mailSender.send(msg);
            log.info("HR email sent to {}", hr.getEmail());
        } catch (MessagingException e) { log.error("HR email failed: {}", e.getMessage()); }
    }

    // ──────────────────────────────────────────────────────────────────────
    // EMAIL 2: HR approves → Admin receives with HR's comments
    // ──────────────────────────────────────────────────────────────────────
    @Async @Override
    public void sendLeaveRequestToAdmin(LeaveRequest lr, Employee admin) {
        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper h = new MimeMessageHelper(msg, true, "UTF-8");
            h.setFrom(from);
            h.setTo(admin.getEmail());
            h.setSubject("⚡ Admin Approval Required – " + lr.getEmployee().getName());

            String approveUrl = baseUrl + "/api/leave/admin-action?token=" + lr.getEmailToken() + "&action=APPROVE";
            String rejectUrl  = baseUrl + "/api/leave/admin-action?token=" + lr.getEmailToken() + "&action=REJECT";

            h.setText(buildAdminEmail(lr, approveUrl, rejectUrl), true);
            mailSender.send(msg);
            log.info("Admin email sent to {}", admin.getEmail());
        } catch (MessagingException e) { log.error("Admin email failed: {}", e.getMessage()); }
    }

    // ──────────────────────────────────────────────────────────────────────
    // EMAIL 3: Final decision → Employee
    // ──────────────────────────────────────────────────────────────────────
    @Async
    @Override
    public void sendLeaveStatusToEmployee(LeaveRequest lr) {
        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper h = new MimeMessageHelper(msg, true, "UTF-8");

            h.setFrom(from);
            h.setTo(lr.getEmployee().getEmail());

            boolean approved = lr.getStatus().name().contains("APPROVED");

            switch (lr.getStatus()) {

                case HR_REJECTED ->
                    h.setSubject("❌ Leave Rejected By HR");

                case ADMIN_APPROVED ->
                    h.setSubject("✅ Leave Approved By Admin");

                case ADMIN_REJECTED ->
                    h.setSubject("❌ Leave Rejected By Admin");

                default ->
                    h.setSubject("Leave Status Update");
            }

            h.setText(buildEmployeeEmail(lr, approved), true);

            mailSender.send(msg);

            log.info("Status email sent to {}", lr.getEmployee().getEmail());

        } catch (MessagingException e) {
            log.error("Employee email failed: {}", e.getMessage());
        }
    }

    // ──────────────────────────────────────────────────────────────────────
    // EMAIL 4: Admin decision → HR informed
    // ──────────────────────────────────────────────────────────────────────
    @Async @Override
    public void sendAdminDecisionToHR(LeaveRequest lr, Employee hr) {
        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper h = new MimeMessageHelper(msg, true, "UTF-8");
            h.setFrom(from);
            h.setTo(hr.getEmail());
            h.setSubject("🔔 Admin Final Decision – " + lr.getEmployee().getName());
            h.setText(buildHRNotifyEmail(lr), true);
            mailSender.send(msg);
        } catch (MessagingException e) { log.error("HR notify email failed: {}", e.getMessage()); }
    }

    // ──────────────────────────────────────────────────────────────────────
    // EMAIL 5: Admin reverts HR rejection → HR re-notified with REVERT context
    // ──────────────────────────────────────────────────────────────────────
    @Async @Override
    public void sendRevertNotificationToHR(LeaveRequest lr, Employee hr, String adminReason) {
        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper h = new MimeMessageHelper(msg, true, "UTF-8");
            h.setFrom(from);
            h.setTo(hr.getEmail());
            h.setSubject("⚠️ Admin Override – Please Reconsider: " + lr.getEmployee().getName());

            String approveUrl = baseUrl + "/api/leave/hr-action?token=" + lr.getEmailToken() + "&action=APPROVE";
            String rejectUrl  = baseUrl + "/api/leave/hr-action?token=" + lr.getEmailToken() + "&action=REJECT";

            h.setText(buildRevertEmail(lr, adminReason, approveUrl, rejectUrl), true);
            mailSender.send(msg);
            log.info("Revert notification sent to HR {}", hr.getEmail());
        } catch (MessagingException e) { log.error("Revert HR email failed: {}", e.getMessage()); }
    }

    // ──────────────────────────────────────────────────────────────────────
    // EMAIL 6: HR rejects → Admin notified with REVERT button
    // ──────────────────────────────────────────────────────────────────────
    @Async @Override
    public void sendHrRejectionNotifyToAdmin(LeaveRequest lr, Employee admin) {
        try {
            MimeMessage msg = mailSender.createMimeMessage();
            MimeMessageHelper h = new MimeMessageHelper(msg, true, "UTF-8");
            h.setFrom(from);
            h.setTo(admin.getEmail());
            h.setSubject("❌ HR Rejected Leave – " + lr.getEmployee().getName() + " [Override option available]");

            String revertUrl = baseUrl + "/api/leave/admin-revert?token=" + lr.getEmailToken();
            h.setText(buildAdminRevertNotifyEmail(lr, revertUrl), true);
            mailSender.send(msg);
            log.info("HR rejection notify sent to admin {}", admin.getEmail());
        } catch (MessagingException e) { log.error("Admin revert notify email failed: {}", e.getMessage()); }
    }

    // ══════════════════════════════════════════════════════════════════════
    // HTML TEMPLATE BUILDERS
    // ══════════════════════════════════════════════════════════════════════

    private String buildHREmail(LeaveRequest lr, TeamAvailabilityReport report,
                                String approveUrl, String rejectUrl) {
        Employee e = lr.getEmployee();
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html><body style='font-family:Arial,sans-serif;background:#f0f4f8;margin:0;padding:20px'>");
        sb.append("<div style='max-width:650px;margin:auto;background:#fff;border-radius:12px;overflow:hidden;box-shadow:0 4px 15px rgba(0,0,0,.1)'>");

        sb.append("<div style='background:linear-gradient(135deg,#1e3a5f,#2196F3);color:#fff;padding:25px 30px'>");
        sb.append("<h2 style='margin:0;font-size:22px'>📋 New Leave Request</h2>");
        sb.append("<p style='margin:5px 0 0;opacity:.85;font-size:13px'>Action required from HR</p></div>");

        sb.append("<div style='padding:25px 30px'>");
        sb.append("<h3 style='color:#1e3a5f;border-bottom:2px solid #e3e8f0;padding-bottom:8px'>Employee Details</h3>");
        sb.append("<table style='width:100%;border-collapse:collapse'>");
        row(sb, "Employee", e.getName() + " (" + e.getEmployeeId() + ")");
        row(sb, "Department", e.getDepartment() != null ? e.getDepartment() : "-");
        row(sb, "Designation", e.getDesignation() != null ? e.getDesignation() : "-");
        row(sb, "Email", e.getEmail());
        sb.append("</table>");

        sb.append("<h3 style='color:#1e3a5f;border-bottom:2px solid #e3e8f0;padding-bottom:8px;margin-top:20px'>Leave Details</h3>");
        sb.append("<table style='width:100%;border-collapse:collapse'>");
        row(sb, "Leave Type", lr.getLeaveType().name().replace("_"," "));
        row(sb, "From",       lr.getFromDate().toString());
        row(sb, "To",         lr.getToDate().toString());
        row(sb, "Days",       lr.getNumberOfDays() + " day(s)");
        row(sb, "Reason",     lr.getReason());
        row(sb, "Risk Score", badge(lr.getRiskScore()));
        row(sb, "Analysis",   lr.getAnalysisNotes() != null ? lr.getAnalysisNotes() : "-");
        sb.append("</table>");

        if (report != null && report.getMembers() != null && !report.getMembers().isEmpty()) {
            String riskColor = "HIGH".equals(report.getTeamRisk()) ? "#f44336"
                             : "MEDIUM".equals(report.getTeamRisk()) ? "#FF9800" : "#4CAF50";

            sb.append("<h3 style='color:#1e3a5f;border-bottom:2px solid #e3e8f0;padding-bottom:8px;margin-top:20px'>")
              .append("👥 Team Availability — ").append(report.getTeamName()).append("</h3>");
            sb.append("<div style='background:#f9fbfd;border-left:4px solid ").append(riskColor)
              .append(";padding:10px 15px;border-radius:4px;margin-bottom:12px'>")
              .append("<strong>").append(report.getSummary()).append("</strong></div>");

            sb.append("<table style='width:100%;border-collapse:collapse;font-size:13px'>");
            sb.append("<tr style='background:#1e3a5f;color:#fff'>")
              .append("<th style='padding:8px 10px;text-align:left'>Name</th>")
              .append("<th style='padding:8px 10px;text-align:left'>Designation</th>")
              .append("<th style='padding:8px 10px;text-align:left'>Status</th>")
              .append("<th style='padding:8px 10px;text-align:left'>Conflict Dates</th></tr>");

            boolean alt = false;
            for (TeamMemberAvailabilityDto m : report.getMembers()) {
                String bg = alt ? "#f5f7fa" : "#fff";
                String statusColor = "AVAILABLE".equals(m.getAvailabilityStatus()) ? "#4CAF50"
                        : "ON_HOLIDAY".equals(m.getAvailabilityStatus()) ? "#9C27B0" : "#f44336";
                sb.append("<tr style='background:").append(bg).append("'>")
                  .append("<td style='padding:7px 10px'>").append(m.getName()).append("</td>")
                  .append("<td style='padding:7px 10px'>").append(nvl(m.getDesignation())).append("</td>")
                  .append("<td style='padding:7px 10px'><span style='color:#fff;background:")
                  .append(statusColor).append(";padding:2px 8px;border-radius:10px;font-size:12px'>")
                  .append(m.getAvailabilityStatus()).append("</span></td>")
                  .append("<td style='padding:7px 10px'>").append(nvl(m.getConflictingLeaveDates())).append("</td>")
                  .append("</tr>");
                alt = !alt;
            }
            sb.append("</table>");
        }

        sb.append("<div style='text-align:center;margin:30px 0'>");
        sb.append("<a href='").append(approveUrl).append("' style='background:#4CAF50;color:#fff;padding:13px 35px;")
          .append("text-decoration:none;border-radius:6px;margin:8px;display:inline-block;font-size:15px;font-weight:bold'>")
          .append("✅ APPROVE</a>");
        sb.append("<a href='").append(rejectUrl).append("' style='background:#f44336;color:#fff;padding:13px 35px;")
          .append("text-decoration:none;border-radius:6px;margin:8px;display:inline-block;font-size:15px;font-weight:bold'>")
          .append("❌ REJECT</a></div>");

        sb.append("<p style='color:#999;font-size:11px;text-align:center'>")
          .append("You can also use the Postman API with your token for actions with detailed comments.</p>");
        sb.append("</div></div></body></html>");
        return sb.toString();
    }

    private String buildAdminEmail(LeaveRequest lr, String approveUrl, String rejectUrl) {
        Employee e = lr.getEmployee();
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html><body style='font-family:Arial;background:#f0f4f8;padding:20px'>");
        sb.append("<div style='max-width:650px;margin:auto;background:#fff;border-radius:12px;overflow:hidden;box-shadow:0 4px 15px rgba(0,0,0,.1)'>");
        sb.append("<div style='background:linear-gradient(135deg,#FF6F00,#FF9800);color:#fff;padding:25px 30px'>");
        sb.append("<h2 style='margin:0'>⚡ Final Approval Required</h2>");
        sb.append("<p style='margin:5px 0 0;opacity:.85;font-size:13px'>HR has approved — your sign-off is needed</p></div>");
        sb.append("<div style='padding:25px 30px'>");
        sb.append("<table style='width:100%;border-collapse:collapse'>");
        row(sb, "Employee",      e.getName() + " (" + e.getEmployeeId() + ")");
        row(sb, "Department",    nvl(e.getDepartment()));
        row(sb, "Leave Type",    lr.getLeaveType().name().replace("_"," "));
        row(sb, "Dates",         lr.getFromDate() + " to " + lr.getToDate());
        row(sb, "Days",          lr.getNumberOfDays() + "");
        row(sb, "Reason",        lr.getReason());
        row(sb, "HR Approved By",nvl(lr.getHrActionBy()));
        row(sb, "HR Comments",   nvl(lr.getHrComments()));
        sb.append("</table>");
        sb.append("<div style='text-align:center;margin:30px 0'>");
        sb.append("<a href='").append(approveUrl)
          .append("' style='background:#4CAF50;color:#fff;padding:13px 35px;text-decoration:none;border-radius:6px;margin:8px;display:inline-block;font-size:15px;font-weight:bold'>✅ FINAL APPROVE</a>");
        sb.append("<a href='").append(rejectUrl)
          .append("' style='background:#f44336;color:#fff;padding:13px 35px;text-decoration:none;border-radius:6px;margin:8px;display:inline-block;font-size:15px;font-weight:bold'>❌ FINAL REJECT</a></div>");
        sb.append("</div></div></body></html>");
        return sb.toString();
    }

    private String buildEmployeeEmail(LeaveRequest lr, boolean approved) {

        String title;
        String color;
        String comments;

        switch (lr.getStatus()) {

            case HR_REJECTED:
                title = "Leave Rejected By HR";
                color = "#f44336";
                comments = lr.getHrComments();
                break;

            case ADMIN_APPROVED:
                title = "Leave Approved By Admin";
                color = "#4CAF50";
                comments = lr.getAdminComments();
                break;

            case ADMIN_REJECTED:
                title = "Leave Rejected By Admin";
                color = "#f44336";
                comments = lr.getAdminComments();
                break;

            default:
                title = approved
                        ? "Leave Approved"
                        : "Leave Rejected";

                color = approved
                        ? "#4CAF50"
                        : "#f44336";

                comments = lr.getHrComments();
        }

        StringBuilder sb = new StringBuilder();

        sb.append("<html><body style='font-family:Arial'>");

        sb.append("<h2 style='color:")
          .append(color)
          .append("'>")
          .append(title)
          .append("</h2>");

        sb.append("<p>Hello ")
          .append(lr.getEmployee().getName())
          .append(",</p>");

        sb.append("<table border='1' cellpadding='8'>");

        row(sb, "Employee ID",
                lr.getEmployee().getEmployeeId());

        row(sb, "Leave Type",
                lr.getLeaveType().name());

        row(sb, "From Date",
                lr.getFromDate().toString());

        row(sb, "To Date",
                lr.getToDate().toString());

        row(sb, "Status",
                lr.getStatus().name());

        row(sb, "Comments",
                comments);

        sb.append("</table>");

        sb.append("<br>");

        sb.append("<p>Regards,<br>")
          .append("Leave Management System</p>");

        sb.append("</body></html>");

        return sb.toString();
    }

    private String buildHRNotifyEmail(LeaveRequest lr) {
        boolean approved = lr.getStatus().name().contains("APPROVED");
        String color = approved ? "#4CAF50" : "#f44336";
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html><body style='font-family:Arial;background:#f0f4f8;padding:20px'>");
        sb.append("<div style='max-width:600px;margin:auto;background:#fff;border-radius:12px;overflow:hidden;box-shadow:0 4px 15px rgba(0,0,0,.1)'>");
        sb.append("<div style='background:").append(color).append(";color:#fff;padding:20px 30px'>");
        sb.append("<h2 style='margin:0'>Admin Final Decision: ")
          .append(approved ? "APPROVED ✅" : "REJECTED ❌").append("</h2></div>");
        sb.append("<div style='padding:25px 30px'><table style='width:100%;border-collapse:collapse'>");
        row(sb, "Employee",      lr.getEmployee().getName() + " (" + lr.getEmployee().getEmployeeId() + ")");
        row(sb, "Leave Type",    lr.getLeaveType().name().replace("_"," "));
        row(sb, "Dates",         lr.getFromDate() + " to " + lr.getToDate());
        row(sb, "Status",        lr.getStatus().name());
        row(sb, "Admin",         nvl(lr.getAdminActionBy()));
        row(sb, "Admin Comments",nvl(lr.getAdminComments()));
        sb.append("</table></div></div></body></html>");
        return sb.toString();
    }

    private String buildRevertEmail(LeaveRequest lr, String adminReason,
                                    String approveUrl, String rejectUrl) {
        Employee e = lr.getEmployee();
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html><body style='font-family:Arial;background:#f0f4f8;padding:20px'>");
        sb.append("<div style='max-width:650px;margin:auto;background:#fff;border-radius:12px;overflow:hidden;box-shadow:0 4px 15px rgba(0,0,0,.1)'>");

        sb.append("<div style='background:linear-gradient(135deg,#E65100,#FF9800);color:#fff;padding:25px 30px'>");
        sb.append("<h2 style='margin:0'>⚠️ Admin Override — Please Reconsider</h2>");
        sb.append("<p style='margin:5px 0 0;opacity:.85;font-size:13px'>Admin has instructed HR to review this rejected leave again</p></div>");

        sb.append("<div style='padding:25px 30px'>");

        sb.append("<div style='background:#FFF3E0;border-left:4px solid #FF9800;padding:12px 16px;border-radius:4px;margin-bottom:20px'>");
        sb.append("<strong style='color:#E65100'>📢 Admin's Reason for Override:</strong><br/>");
        sb.append("<span style='color:#555'>").append(adminReason).append("</span></div>");

        sb.append("<h3 style='color:#1e3a5f;border-bottom:2px solid #e3e8f0;padding-bottom:8px'>Leave Details</h3>");
        sb.append("<table style='width:100%;border-collapse:collapse'>");
        row(sb, "Employee",   e.getName() + " (" + e.getEmployeeId() + ")");
        row(sb, "Department", nvl(e.getDepartment()));
        row(sb, "Leave Type", lr.getLeaveType().name().replace("_"," "));
        row(sb, "From",       lr.getFromDate().toString());
        row(sb, "To",         lr.getToDate().toString());
        row(sb, "Days",       lr.getNumberOfDays() + " day(s)");
        row(sb, "Reason",     lr.getReason());
        row(sb, "Risk Score", badge(lr.getRiskScore()));
        sb.append("</table>");

        sb.append("<div style='text-align:center;margin:30px 0'>");
        sb.append("<a href='").append(approveUrl)
          .append("' style='background:#4CAF50;color:#fff;padding:13px 35px;text-decoration:none;border-radius:6px;margin:8px;display:inline-block;font-size:15px;font-weight:bold'>✅ APPROVE</a>");
        sb.append("<a href='").append(rejectUrl)
          .append("' style='background:#f44336;color:#fff;padding:13px 35px;text-decoration:none;border-radius:6px;margin:8px;display:inline-block;font-size:15px;font-weight:bold'>❌ REJECT</a></div>");

        sb.append("<p style='color:#999;font-size:11px;text-align:center'>This leave was previously rejected by HR. Admin has requested a second review.</p>");
        sb.append("</div></div></body></html>");
        return sb.toString();
    }

    private String buildAdminRevertNotifyEmail(LeaveRequest lr, String revertUrl) {
        Employee e = lr.getEmployee();
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html><body style='font-family:Arial;background:#f0f4f8;padding:20px'>");
        sb.append("<div style='max-width:650px;margin:auto;background:#fff;border-radius:12px;overflow:hidden;box-shadow:0 4px 15px rgba(0,0,0,.1)'>");

        sb.append("<div style='background:linear-gradient(135deg,#b71c1c,#f44336);color:#fff;padding:25px 30px'>");
        sb.append("<h2 style='margin:0'>❌ HR Has Rejected a Leave Request</h2>");
        sb.append("<p style='margin:5px 0 0;opacity:.85;font-size:13px'>You can override this decision using the REVERT button below</p></div>");

        sb.append("<div style='padding:25px 30px'>");

        sb.append("<table style='width:100%;border-collapse:collapse'>");
        row(sb, "Employee",   e.getName() + " (" + e.getEmployeeId() + ")");
        row(sb, "Department", nvl(e.getDepartment()));
        row(sb, "Leave Type", lr.getLeaveType().name().replace("_"," "));
        row(sb, "From",       lr.getFromDate().toString());
        row(sb, "To",         lr.getToDate().toString());
        row(sb, "Days",       lr.getNumberOfDays() + " day(s)");
        row(sb, "Reason",     lr.getReason());
        row(sb, "HR Rejected By", nvl(lr.getHrActionBy()));
        row(sb, "HR Comments",    nvl(lr.getHrComments()));
        sb.append("</table>");

        sb.append("<div style='background:#FFF3E0;border-left:4px solid #FF9800;padding:12px 16px;border-radius:4px;margin:20px 0'>");
        sb.append("<strong style='color:#E65100'>ℹ️ Action Available:</strong><br/>");
        sb.append("<span style='color:#555'>If you believe this employee deserves the leave, click <strong>REVERT TO HR</strong> below. ");
        sb.append("HR will receive a new email with your instruction to reconsider.</span></div>");

        sb.append("<div style='text-align:center;margin:25px 0'>");
        sb.append("<a href='").append(revertUrl)
          .append("' style='background:#FF9800;color:#fff;padding:13px 40px;text-decoration:none;border-radius:6px;display:inline-block;font-size:16px;font-weight:bold'>↩️ REVERT TO HR</a>");
        sb.append("</div>");

        sb.append("<p style='color:#999;font-size:11px;text-align:center'>If you agree with HR's decision, no action needed. Employee has already been notified of the rejection.</p>");
        sb.append("</div></div></body></html>");
        return sb.toString();
    }

    // ── HTML helpers ──────────────────────────────────────────────────────
    private void row(StringBuilder sb, String label, String value) {
        sb.append("<tr><td style='padding:8px 10px;font-weight:bold;color:#555;width:38%;border-bottom:1px solid #eee'>")
          .append(label).append("</td><td style='padding:8px 10px;border-bottom:1px solid #eee'>")
          .append(value != null ? value : "-").append("</td></tr>");
    }
    private String badge(LeaveRequest.RiskScore score) {
        if (score == null) return "-";
        String c = switch(score){ case LOW -> "#4CAF50"; case MEDIUM -> "#FF9800"; case HIGH -> "#f44336"; };
        return "<span style='background:"+c+";color:#fff;padding:2px 10px;border-radius:10px;font-size:12px'>"+score.name()+"</span>";
    }
    private String nvl(String s) { return s != null ? s : "-"; }
}