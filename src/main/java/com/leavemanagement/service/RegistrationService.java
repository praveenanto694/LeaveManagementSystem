package com.leavemanagement.service;

import com.leavemanagement.dto.RegistrationRequest;
import com.leavemanagement.dto.RegistrationResponse;
import com.leavemanagement.dto.ReportingManagerResponse;
import com.leavemanagement.entity.Employee;
import com.leavemanagement.entity.EmployeeMaster;
import com.leavemanagement.enums.Role;
import com.leavemanagement.exception.EmployeeAlreadyRegisteredException;
import com.leavemanagement.exception.EmployeeDetailsMismatchException;
import com.leavemanagement.exception.EmployeeInactiveException;
import com.leavemanagement.repository.EmployeeRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom;
import java.time.LocalDateTime;

@Slf4j
@Service
public class RegistrationService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMasterService employeeMasterService;
    private static final String USERNAME_CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private final SecureRandom random = new SecureRandom();
    private static final String PASSWORD_CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%&*";
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(EmployeeRepository employeeRepository, EmployeeMasterService employeeMasterService, PasswordEncoder passwordEncoder)
    {
        this.employeeRepository = employeeRepository;
        this.employeeMasterService = employeeMasterService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public RegistrationResponse register(RegistrationRequest request){

        log.info("Registration initiated for employeeId: {}",request.getEmployeeId());
        EmployeeMaster employeeMasterResult = employeeMasterService.getEmployeeById(request.getEmployeeId());

        if(!employeeMasterResult.isActive()){

            throw new EmployeeInactiveException("The Employee is not Active in our Company");
        }

        validateEmployeeDetails(request, employeeMasterResult);

        log.debug("Employee Details validated successfully");

        if(employeeRepository.existsByEmployeeId(request.getEmployeeId())){
            log.warn("Duplicate registration attempt for employeeId: {}", request.getEmployeeId());
            throw new EmployeeAlreadyRegisteredException("Employee already registered");
        }

        Role role = determineRole(employeeMasterResult.getDesignation());

        String username = generateUsername();

        String password = generatePassword();

        String passwordHash = passwordEncoder.encode(password);

        LocalDateTime now = LocalDateTime.now();

        Employee employee = new Employee();

        employee.setName(employeeMasterResult.getName());
        employee.setEmployeeId(employeeMasterResult.getEmployeeId());
        employee.setEmail(employeeMasterResult.getEmail());
        employee.setUsername(username);
        employee.setPasswordHash(passwordHash);
        employee.setPhoneNumber(employeeMasterResult.getPhoneNumber());
        employee.setDepartment(employeeMasterResult.getDepartment());
        employee.setActive(employeeMasterResult.isActive());
        employee.setCreatedAt(now);
        employee.setUpdatedAt(now);
        employee.setDesignation(employeeMasterResult.getDesignation());
        employee.setReportingManagerId(employeeMasterResult.getReportingManagerId());
        employee.setRole(role);
        employee.setLocation(employeeMasterResult.getLocation());

        Employee savedEmployee = employeeRepository.save(employee);

        RegistrationResponse response = new RegistrationResponse();

        response.setEmployeeId(savedEmployee.getEmployeeId());
        response.setName(savedEmployee.getName());
        response.setDepartment(savedEmployee.getDepartment());
        response.setDesignation(savedEmployee.getDesignation());
        response.setPhoneNumber(savedEmployee.getPhoneNumber());
        response.setEmail(savedEmployee.getEmail());
        response.setLocation(savedEmployee.getLocation());
        response.setUsername(savedEmployee.getUsername());
        response.setPassword(password);
        response.setRole(savedEmployee.getRole());

        if (savedEmployee.getReportingManagerId() != null) {

            EmployeeMaster manager = employeeMasterService
                    .getEmployeeById(savedEmployee.getReportingManagerId());

            ReportingManagerResponse managerResponse = new ReportingManagerResponse();

            managerResponse.setEmployeeId(manager.getEmployeeId());
            managerResponse.setName(manager.getName());

            response.setReportingManager(managerResponse);
        }

        log.info("Registration processing completed for employeeId: {}",savedEmployee.getEmployeeId());
        return response;
    }


    private void validateEmployeeDetails(RegistrationRequest request,EmployeeMaster employeeMaster){

        if(!request.getName().equalsIgnoreCase(employeeMaster.getName()) ||
                !request.getDesignation().equalsIgnoreCase(employeeMaster.getDesignation())||
                        !request.getDepartment().equalsIgnoreCase(employeeMaster.getDepartment()) ||
                                !request.getPhoneNumber().equals(employeeMaster.getPhoneNumber())||
                                        !request.getEmail().equalsIgnoreCase(employeeMaster.getEmail())){
            throw new EmployeeDetailsMismatchException("Employee details do not match");
        }
    }


    private Role determineRole(String designation) {
        return switch (designation) {
            case "Engineering Manager", "QA Manager" -> Role.MANAGER;
            case "System Administrator" -> Role.ADMIN;
            default -> Role.EMPLOYEE;
        };
    }

    private String generateUsername(){

        StringBuilder usernameSB = new StringBuilder();
        do {
            usernameSB.setLength(0);
            for(int i = 0; i < 7; i++){
                char letter = USERNAME_CHARACTERS.charAt(random.nextInt(USERNAME_CHARACTERS.length()));
                usernameSB.append(letter);
            }
        }while (employeeRepository.existsByUsername(usernameSB.toString()));

        return usernameSB.toString();
    }

    private String generatePassword() {

        StringBuilder passwordSB = new StringBuilder();
        String password;
        do {
            passwordSB.setLength(0);

            for (int i = 0; i < 12; i++) {
                char letter = PASSWORD_CHARACTERS.charAt(
                        random.nextInt(PASSWORD_CHARACTERS.length()));
                passwordSB.append(letter);
            }
            password = passwordSB.toString();
        } while (!password.matches(
                "^(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[!@#$%&*]).{12}$"));
        return password;
    }
}