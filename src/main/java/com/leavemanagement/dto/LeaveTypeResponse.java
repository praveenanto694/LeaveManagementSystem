package com.leavemanagement.dto;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LeaveTypeResponse {

    private String leaveType;
    private String description;
    private int annualEligibility;
}
