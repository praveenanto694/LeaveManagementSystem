package com.leavemanagement.controller;

import com.leavemanagement.dto.ApiResponse;
import com.leavemanagement.dto.RegistrationRequest;
import com.leavemanagement.dto.RegistrationResponse;
import com.leavemanagement.service.RegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegistrationResponse>> register(
            @Valid @RequestBody RegistrationRequest request) {

        RegistrationResponse response = registrationService.register(request);

        ApiResponse<RegistrationResponse> apiResponse =
                new ApiResponse<>("Employee registered successfully", response);

        return ResponseEntity.status(HttpStatus.CREATED).body(apiResponse);
    }
}