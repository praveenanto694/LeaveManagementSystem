package com.leavemanagement.service;

import com.leavemanagement.dto.LoginRequest;
import com.leavemanagement.dto.LoginResponse;
import com.leavemanagement.entity.Employee;
import com.leavemanagement.exception.EmployeeInactiveException;
import com.leavemanagement.exception.InvalidCredentialsException;
import com.leavemanagement.repository.EmployeeRepository;
import com.leavemanagement.security.JwtService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
public class LoginService {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public LoginService(EmployeeRepository employeeRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest loginRequest){

        log.info("Starting credential validation");

        Optional<Employee> employee = employeeRepository.findByUsername(loginRequest.getUsername());

        credentialValidation(employee, loginRequest.getPassword());

        log.info("Provided credentials validated successfully");

        if(!employee.get().isActive()){
            log.info("Employee Active flag is : False");
            throw new EmployeeInactiveException("Employee is not active in our Company");
        }
        log.info("Employee Active flag is : True");

        Employee authenticatedEmployee = employee.get();

        String accessToken = jwtService.generateToken(authenticatedEmployee);

        LoginResponse response = new LoginResponse();

        response.setAccessToken(accessToken);
        response.setTokenType("Bearer");
        response.setExpiresIn(jwtService.getExpiration());
        response.setEmployeeId(authenticatedEmployee.getEmployeeId());
        response.setUsername(authenticatedEmployee.getUsername());
        response.setRole(authenticatedEmployee.getRole());

        log.info("Login successful for employeeId: {}",
                authenticatedEmployee.getEmployeeId());

        return response;
    }

    private void credentialValidation(Optional<Employee> employee, String password){

        if(employee.isEmpty()){
            throw new InvalidCredentialsException("Invalid username or password");
        }

        if(!passwordEncoder.matches(password, employee.get().getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid username or password");
        }
    }
}