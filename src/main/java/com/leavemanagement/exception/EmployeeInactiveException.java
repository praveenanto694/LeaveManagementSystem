package com.leavemanagement.exception;

public class EmployeeInactiveException extends RuntimeException{

    public EmployeeInactiveException(String message){
        super(message);
    }
}
