package com.QuantumParadigm.LeaveManagement.DTO;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LeaveBalanceResponse {
    private Long employeeId;
    private String employeeName;
    private String employeeIdStr;
    private Integer monthlyQuota;
    private Integer takenThisMonth;
    private Integer remainingThisMonth;
    private Integer totalTakenThisYear;
    private Integer holidaysAvailed;
    private Integer trackingMonth;
    private Integer trackingYear;
}