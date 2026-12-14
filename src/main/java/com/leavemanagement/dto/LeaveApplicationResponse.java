package com.leavemanagement.dto;

import com.leavemanagement.enums.LeaveStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;


@Getter
@Setter
public class LeaveApplicationResponse {

    private Long leaveRequestId;
    private String employeeId;
    private String leaveType;
    private LocalDate fromDate;
    private LocalDate toDate;
    private int daysCount;
    private String reason;
    private LeaveStatus status;
    private String reportingManagerId;

}
