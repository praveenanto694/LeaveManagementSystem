package com.leavemanagement.service;


import com.leavemanagement.entity.EmployeeMaster;
import com.leavemanagement.exception.EmployeeNotFoundException;
import com.leavemanagement.repository.EmployeeMasterRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class EmployeeMasterService {

    private final EmployeeMasterRepository employeeMasterRepository;

    public EmployeeMasterService(EmployeeMasterRepository employeeMasterRepository)
    {
        this.employeeMasterRepository = employeeMasterRepository;
    }

    public EmployeeMaster getEmployeeById(String employeeId) {

        Optional<EmployeeMaster> employee = employeeMasterRepository.findById(employeeId);

        if(employee.isEmpty())
        {
            throw new EmployeeNotFoundException("Employee not found");
        }
        return employee.get();
    }
}