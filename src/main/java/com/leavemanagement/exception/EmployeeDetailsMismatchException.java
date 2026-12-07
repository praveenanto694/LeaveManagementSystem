package com.leavemanagement.exception;

public class EmployeeDetailsMismatchException extends RuntimeException{

    public EmployeeDetailsMismatchException(String message){
        super(message);
    }
}
