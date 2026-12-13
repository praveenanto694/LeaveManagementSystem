package com.leavemanagement.controller;


import com.leavemanagement.dto.ApiResponse;
import com.leavemanagement.dto.LeaveBalanceResponse;
import com.leavemanagement.dto.LeaveTypeResponse;
import com.leavemanagement.service.LeaveService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
public class LeaveController {

    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    @GetMapping("/types")
    public ResponseEntity<ApiResponse<List<LeaveTypeResponse>>> getActiveLeaveTypes()
    {
        List<LeaveTypeResponse> leaveTypeResponse = leaveService.getActiveLeaveTypes();

        ApiResponse<List<LeaveTypeResponse>> apiResponse =
                new ApiResponse<>("Leave types retrieved successfully", leaveTypeResponse);

        return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
    }


    @GetMapping("/me/balance")
    public ResponseEntity<ApiResponse<List<LeaveBalanceResponse>>> getEmployeeLeaveBalance(@AuthenticationPrincipal Jwt jwt)
    {

        String employeeId = jwt.getClaimAsString("employeeId");

        List<LeaveBalanceResponse> leaveBalanceResponse = leaveService.getEmployeeLeaveBalance(employeeId);

        ApiResponse<List<LeaveBalanceResponse>> apiResponse =
                new ApiResponse<>("Employee leave balance retrieved successfully", leaveBalanceResponse);

        return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
    }
}
