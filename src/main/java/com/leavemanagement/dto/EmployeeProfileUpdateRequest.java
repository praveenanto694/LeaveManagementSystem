package com.leavemanagement.dto;


import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeeProfileUpdateRequest {

    @Pattern(regexp = ".*\\S.*", message = "Name must not be blank")
    private String name;

    @Pattern(regexp = ".*\\S.*", message = "Location must not be blank")
    private String location;

    @Pattern(
            regexp = "^[0-9]{10}$",
            message = "Phone number must contain 10 digits"
    )
    private String phoneNumber;

}
