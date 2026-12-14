package com.leavemanagement.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;

import java.time.LocalDate;

@Getter
@Setter
public class LeaveApplicationRequest {


    @NotBlank(message = "Leave Type is mandatory/should not be blank")
    private String leaveType;

    @NotNull(message = "From date is mandatory")
    @FutureOrPresent(message = "Date must be today or in the future")
    private LocalDate fromDate;

    @NotNull(message = "To date is mandatory")
    @FutureOrPresent(message = "Date must be today or in the future")
    private LocalDate toDate;

    @NotBlank(message = "Reason is mandatory")
    @Size(max = 500, message = "Reason must not exceed 500 characters")
    private String reason;
}
