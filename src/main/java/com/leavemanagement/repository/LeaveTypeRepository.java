package com.leavemanagement.repository;

import com.leavemanagement.entity.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface LeaveTypeRepository extends JpaRepository<LeaveType, String> {

    List<LeaveType> findByActiveTrue();

    @Query("SELECT lt.leaveType FROM LeaveType lt WHERE lt.active = true")
    List<String> findActiveLeaveTypeNames();
}