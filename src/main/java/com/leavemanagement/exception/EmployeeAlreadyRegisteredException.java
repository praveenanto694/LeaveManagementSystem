package com.leavemanagement.exception;

public class EmployeeAlreadyRegisteredException extends RuntimeException{

    public EmployeeAlreadyRegisteredException(String message){
        super(message);
    }
}
