package com.leavemanagement.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LeaveBalanceResponse {

    private String leaveType;
    private int annualEligibility;
    private int usedDays;
    private int pendingApprovalDays;
    private int availableDays;
}
