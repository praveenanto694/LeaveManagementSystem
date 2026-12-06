package com.leavemanagement.service;

import com.leavemanagement.dto.RegistrationRequest;
import com.leavemanagement.dto.RegistrationResponse;
import com.leavemanagement.entity.EmployeeMaster;
import com.leavemanagement.enums.Role;
import com.leavemanagement.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
public class RegistrationService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMasterService employeeMasterService;
    private static final String USERNAME_CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private final SecureRandom random = new SecureRandom();
    private static final String PASSWORD_CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%&*";

    public RegistrationService(EmployeeRepository employeeRepository, EmployeeMasterService employeeMasterService)
    {
        this.employeeRepository = employeeRepository;
        this.employeeMasterService = employeeMasterService;
    }

    public RegistrationResponse register(RegistrationRequest request){

        EmployeeMaster employeeMasterResult = employeeMasterService.getEmployeeById(request.getEmployeeId());

        if(!employeeMasterResult.isActive()){

            throw new IllegalArgumentException("The Employee is not Active in our Company");
        }

        validateEmployeeDetails(request, employeeMasterResult);

        System.out.println("Employee Details match with the master employees record");

        if(employeeRepository.existsByEmployeeId(request.getEmployeeId())){
            throw new IllegalArgumentException("Employee already registered");
        }

        Role role = determineRole(employeeMasterResult.getDesignation());

        String username = generateUsername();

        String password = generatePassword();

        return null;
    }


    private void validateEmployeeDetails(RegistrationRequest request,EmployeeMaster employeeMaster){

        if(!request.getName().equalsIgnoreCase(employeeMaster.getName()) ||
                !request.getDesignation().equalsIgnoreCase(employeeMaster.getDesignation())||
                        !request.getDepartment().equalsIgnoreCase(employeeMaster.getDepartment()) ||
                                !request.getPhoneNumber().equals(employeeMaster.getPhoneNumber())||
                                        !request.getEmail().equalsIgnoreCase(employeeMaster.getEmail())){
            throw new IllegalArgumentException("Employee details do not match");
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