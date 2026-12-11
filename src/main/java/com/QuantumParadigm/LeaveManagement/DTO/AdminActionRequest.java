package com.QuantumParadigm.LeaveManagement.DTO;

import lombok.Data;

@Data
public class AdminActionRequest {
   private String comments;
   // action: "APPROVE" or "REJECT"
   private String action;
}
