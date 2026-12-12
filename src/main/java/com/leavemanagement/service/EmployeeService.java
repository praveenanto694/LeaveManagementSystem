package com.leavemanagement.service;

import com.leavemanagement.dto.EmployeeProfileResponse;
import com.leavemanagement.dto.EmployeeProfileUpdateRequest;
import com.leavemanagement.dto.ReportingManagerResponse;
import com.leavemanagement.entity.Employee;
import com.leavemanagement.entity.EmployeeMaster;
import com.leavemanagement.exception.EmployeeInactiveException;
import com.leavemanagement.exception.EmployeeNotFoundException;
import com.leavemanagement.exception.InvalidRequestException;
import com.leavemanagement.repository.EmployeeRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Slf4j
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMasterService employeeMasterService;

    public EmployeeService(EmployeeRepository employeeRepository, EmployeeMasterService employeeMasterService)
    {
        this.employeeRepository = employeeRepository;
        this.employeeMasterService = employeeMasterService;
    }

    public EmployeeProfileResponse getEmployeeDetails(String employeeId){

        Employee employee = getActiveEmployee(employeeId);

        return mapToProfileResponse(employee);
    }


    @Transactional
    public EmployeeProfileResponse updateEmployeeDetails(String employeeId, EmployeeProfileUpdateRequest request){

        if(request.getName() == null && request.getLocation() == null && request.getPhoneNumber() == null)
        {
            throw new InvalidRequestException("At least one field must be provided for update");
        }

        Employee employee = getActiveEmployee(employeeId);

        if(request.getName() != null)
            employee.setName(request.getName());
        if(request.getPhoneNumber() != null)
            employee.setPhoneNumber(request.getPhoneNumber());
        if(request.getLocation() != null)
            employee.setLocation(request.getLocation());

        LocalDateTime now = LocalDateTime.now();
        employee.setUpdatedAt(now);

        Employee savedEmployee = employeeRepository.save(employee);

        return mapToProfileResponse(savedEmployee);
    }

    private Employee getActiveEmployee(String employeeId){

        Optional<Employee> employeeResult = employeeRepository.findByEmployeeId(employeeId);

        if(employeeResult.isEmpty())
        {
            log.info("Employee with ID {} is not present in DB", employeeId);
            throw new EmployeeNotFoundException("Employee is not present in the DB");
        }

        if(!employeeResult.get().isActive()){
            throw  new EmployeeInactiveException("Employee is not active");
        }

        return employeeResult.get();
    }


    private EmployeeProfileResponse mapToProfileResponse(Employee employee){

        EmployeeProfileResponse employeeProfileResponse = new EmployeeProfileResponse();

        employeeProfileResponse.setEmployeeId(employee.getEmployeeId());
        employeeProfileResponse.setName(employee.getName());
        employeeProfileResponse.setUsername(employee.getUsername());
        employeeProfileResponse.setDepartment(employee.getDepartment());
        employeeProfileResponse.setDesignation(employee.getDesignation());
        employeeProfileResponse.setEmail(employee.getEmail());
        employeeProfileResponse.setLocation(employee.getLocation());
        employeeProfileResponse.setPhoneNumber(employee.getPhoneNumber());
        employeeProfileResponse.setRole(employee.getRole());
        employeeProfileResponse.setActive(employee.isActive());

        if(employee.getReportingManagerId() != null)
        {
            EmployeeMaster reportingManager = employeeMasterService.getEmployeeById(employee.getReportingManagerId());

            ReportingManagerResponse managerResponse = new ReportingManagerResponse();

            managerResponse.setEmployeeId(reportingManager.getEmployeeId());
            managerResponse.setName(reportingManager.getName());

            employeeProfileResponse.setReportingManager(managerResponse);
        }
        return employeeProfileResponse;
    }
}
