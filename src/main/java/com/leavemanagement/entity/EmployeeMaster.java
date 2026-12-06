package com.leavemanagement.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "employee_master")
public class EmployeeMaster {

    public EmployeeMaster()
    {    }

    @Id
    @Column(name = "employee_id",nullable = false, length = 20)
    private String employeeId;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "email", nullable = false, unique = true, length=150)
    private String email;

    @Column(name = "department", nullable = false, length = 100)
    private String department;

    @Column(name = "designation", nullable = false, length=100)
    private String designation;

    @Column(name = "phone_number", nullable = false,length=15)
    private String phoneNumber;

    @Column(name = "location", nullable = false,length= 100)
    private String location;

    @Column(name = "reporting_manager_id", nullable = true, length= 20)
    private String reportingManagerId;

    @Column(name = "active", nullable = false)
    private boolean active;


    public String getEmployeeId() {
        return employeeId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getDepartment() {
        return department;
    }

    public String getDesignation() {
        return designation;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getLocation() {
        return location;
    }

    public String getReportingManagerId() {
        return reportingManagerId;
    }

    public boolean isActive() {
        return active;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public void setReportingManagerId(String reportingManagerId) {
        this.reportingManagerId = reportingManagerId;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}