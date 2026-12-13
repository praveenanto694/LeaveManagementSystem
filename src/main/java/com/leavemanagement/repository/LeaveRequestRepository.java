package com.leavemanagement.repository;

import com.leavemanagement.entity.LeaveRequest;
import com.leavemanagement.enums.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    List<LeaveRequest> findByEmployee_EmployeeId(String employeeId);

    Optional<LeaveRequest> findByLeaveRequestIdAndEmployee_EmployeeId(Long leaveRequestId, String employeeId);

    @Query("""
    SELECT COUNT(lr)
    FROM LeaveRequest lr
    WHERE lr.employee.employeeId = :employeeId
    AND lr.status IN :statuses
    AND lr.fromDate <= :toDate
    AND lr.toDate >= :fromDate
    """)
    long countOverlappingRequests(
            @Param("employeeId") String employeeId,
            @Param("statuses") List<LeaveStatus> statuses,
            @Param("fromDate") LocalDate fromDate,
            @Param("toDate") LocalDate toDate);
}