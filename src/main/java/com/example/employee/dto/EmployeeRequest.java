package com.example.employee.dto;

import com.example.employee.entity.EmployeeStatus;
import com.example.employee.entity.Role;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeRequest(
    @NotBlank(message = "Name is required") @Size(max = 100) String name,
    @NotBlank(message = "Email is required") @Email(message = "Email is invalid") @Size(max = 150) String email,
    @NotBlank(message = "Mobile number is required")
    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Mobile number must be 10 digits starting with 6-9")
    String mobileNumber,
    @NotBlank(message = "Department is required") @Size(max = 100) String department,
    @NotBlank(message = "Designation is required") @Size(max = 100) String designation,
    @NotNull(message = "Salary is required") @Positive(message = "Salary must be greater than zero")
    @Digits(integer = 10, fraction = 2) BigDecimal salary,
    @NotNull(message = "Joining date is required") LocalDate joiningDate,
    @NotNull(message = "Status is required") EmployeeStatus status,
    @Size(min = 8, max = 72, message = "Password must be 8-72 characters") String password,
    Role role
) {}
