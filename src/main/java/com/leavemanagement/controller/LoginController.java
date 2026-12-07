package com.leavemanagement.controller;

import com.leavemanagement.dto.ApiResponse;
import com.leavemanagement.dto.LoginRequest;
import com.leavemanagement.dto.LoginResponse;
import com.leavemanagement.service.LoginService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class LoginController {

    private final LoginService loginService;

    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse response = loginService.login(request);

        ApiResponse<LoginResponse> apiResponse =
                new ApiResponse<>("Successfully logged in", response);

        return ResponseEntity.ok(apiResponse);
    }
}