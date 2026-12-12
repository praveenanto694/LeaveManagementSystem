package com.leavemanagement.controller;


import com.leavemanagement.dto.ApiResponse;
import com.leavemanagement.dto.EmployeeProfileResponse;
import com.leavemanagement.dto.EmployeeProfileUpdateRequest;
import com.leavemanagement.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<EmployeeProfileResponse>> getEmployeeProfile(
            @AuthenticationPrincipal Jwt jwt)
    {
        String employeeId = jwt.getClaimAsString("employeeId");

        EmployeeProfileResponse response = employeeService.getEmployeeDetails(employeeId);

        ApiResponse<EmployeeProfileResponse> apiResponse =
                new ApiResponse<>("Employee profile retrieved successfully", response);

        return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
    }


    @PatchMapping("/me")
    public ResponseEntity<ApiResponse<EmployeeProfileResponse>> updateEmployeeProfile(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody EmployeeProfileUpdateRequest request){
        String employeeId = jwt.getClaimAsString("employeeId");
        EmployeeProfileResponse response = employeeService.updateEmployeeDetails(employeeId, request);
        ApiResponse<EmployeeProfileResponse> apiResponse =
                new ApiResponse<>("Employee profile updated successfully", response);

        return ResponseEntity.status(HttpStatus.OK).body(apiResponse);
    }
}
