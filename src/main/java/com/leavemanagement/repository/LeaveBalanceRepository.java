package com.leavemanagement.repository;

import com.leavemanagement.entity.LeaveBalance;
import com.leavemanagement.entity.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, Long> {

    List<LeaveBalance> findByEmployee_EmployeeIdAndYear(
            String employeeId, int year);

    Optional<LeaveBalance> findByEmployee_EmployeeIdAndLeaveTypeAndYear(
            String employeeId, LeaveType leaveType, int year);
}