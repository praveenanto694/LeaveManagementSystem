package com.leavemanagement.dto;

import com.leavemanagement.enums.Role;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeeProfileResponse {

    private String employeeId;
    private String name;
    private String username;
    private String email;
    private String department;
    private String designation;
    private String phoneNumber;
    private String location;
    private Role role;
    private ReportingManagerResponse reportingManager;
    private boolean active;
}
