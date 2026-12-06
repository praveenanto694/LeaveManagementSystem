package com.leavemanagement.repository;

import com.leavemanagement.entity.EmployeeMaster;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeMasterRepository
        extends JpaRepository<EmployeeMaster, String> {

}