package com.leavemanagement.service;


import com.leavemanagement.dto.LeaveApplicationRequest;
import com.leavemanagement.dto.LeaveApplicationResponse;
import com.leavemanagement.dto.LeaveBalanceResponse;
import com.leavemanagement.dto.LeaveTypeResponse;
import com.leavemanagement.entity.Employee;
import com.leavemanagement.entity.LeaveBalance;
import com.leavemanagement.entity.LeaveType;
import com.leavemanagement.exception.EmployeeInactiveException;
import com.leavemanagement.exception.EmployeeNotFoundException;
import com.leavemanagement.exception.InvalidRequestException;
import com.leavemanagement.repository.EmployeeRepository;
import com.leavemanagement.repository.LeaveBalanceRepository;
import com.leavemanagement.repository.LeaveRequestRepository;
import com.leavemanagement.repository.LeaveTypeRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class LeaveService {

    private final LeaveTypeRepository leaveTypeRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeRepository employeeRepository;


    public LeaveService(LeaveTypeRepository leaveTypeRepository, LeaveBalanceRepository leaveBalanceRepository, LeaveRequestRepository leaveRequestRepository, EmployeeRepository employeeRepository) {
        this.leaveTypeRepository = leaveTypeRepository;
        this.leaveBalanceRepository = leaveBalanceRepository;
        this.leaveRequestRepository = leaveRequestRepository;
        this.employeeRepository = employeeRepository;
    }


    public List<LeaveTypeResponse> getActiveLeaveTypes(){

        List<LeaveType> activeLeaveTypes = leaveTypeRepository.findByActiveTrue();

        List<LeaveTypeResponse> responseList = new ArrayList<>();

        for(LeaveType type : activeLeaveTypes)
        {
            LeaveTypeResponse leaveTypeResponse = new LeaveTypeResponse();
            leaveTypeResponse.setLeaveType(type.getLeaveType());
            leaveTypeResponse.setDescription(type.getDescription());
            leaveTypeResponse.setAnnualEligibility(type.getAnnualEligibility());

            responseList.add(leaveTypeResponse);
        }
        return responseList;
    }

    @Transactional(readOnly = true)
    public List<LeaveBalanceResponse> getEmployeeLeaveBalance(String employeeId){

        List<LeaveBalanceResponse> finalResponse = new ArrayList<>();
        int currentYear = LocalDate.now().getYear();

        getActiveEmployee(employeeId);

        List<LeaveType> activeLeaveTypes = leaveTypeRepository.findByActiveTrue();

        for (LeaveType leaveType : activeLeaveTypes)
        {

            Optional<LeaveBalance> balance = getLeaveBalanceByType(employeeId, leaveType, currentYear);
            LeaveBalanceResponse tempResponse = new LeaveBalanceResponse();

            if(balance.isEmpty())
            {
                tempResponse.setAnnualEligibility(leaveType.getAnnualEligibility());
                tempResponse.setLeaveType(leaveType.getLeaveType());
                tempResponse.setAvailableDays(leaveType.getAnnualEligibility());
                tempResponse.setPendingApprovalDays(0);
                tempResponse.setUsedDays(0);
            }
            else
            {
                LeaveBalance leaveBalanceTemp = balance.get();
                tempResponse.setAnnualEligibility(leaveBalanceTemp.getAnnualEligibility());
                tempResponse.setLeaveType(leaveBalanceTemp.getLeaveType().getLeaveType());
                tempResponse.setPendingApprovalDays(leaveBalanceTemp.getPendingApprovalDays());
                tempResponse.setUsedDays(leaveBalanceTemp.getUsedDays());
                tempResponse.setAvailableDays(getAvailableDays(leaveBalanceTemp.getAnnualEligibility(), leaveBalanceTemp.getUsedDays(), leaveBalanceTemp.getPendingApprovalDays()));

            }

            finalResponse.add(tempResponse);
        }

        return finalResponse;
    }

    @Transactional
    public LeaveApplicationResponse applyLeave(String employeeId, LeaveApplicationRequest request) {

        Employee employee = getActiveEmployee(employeeId);

        if(employee.getReportingManagerId() == null){
            throw new InvalidRequestException("There is no reporting manager for your employee ID");
        }

        if(!leaveTypeRepository.findActiveLeaveTypeNames().contains(request.getLeaveType()))
        {
            throw new InvalidRequestException("The selected leave tyoe cannot be used by employees. Please select other leaves");
        }

        LeaveType leaveType = leaveTypeRepository.findByLeaveType(request.getLeaveType());

        Optional<LeaveBalance> leaveBalance = getLeaveBalanceByType(employeeId, leaveType, LocalDate.now().getYear());

        return null;
    }


    private Employee getActiveEmployee(String employeeId){

        Optional<Employee> employeeResult = employeeRepository.findByEmployeeIdForUpdate(employeeId);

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
    private int getAvailableDays(int annualEligible, int usedDays, int pendingApproval){
        return annualEligible-usedDays-pendingApproval;
    }


    private Optional<LeaveBalance> getLeaveBalanceByType(String employeeId, LeaveType leaveType, int year)
    {
        return leaveBalanceRepository.findByEmployee_EmployeeIdAndLeaveTypeAndYear(employeeId, leaveType, year);
    }
}
