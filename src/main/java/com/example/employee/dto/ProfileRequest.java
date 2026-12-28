package com.example.employee.dto;

import jakarta.validation.constraints.*;

public record ProfileRequest(
    @NotBlank @Size(max = 100) String name,
    @NotBlank @Pattern(regexp = "^[6-9]\\d{9}$", message = "Mobile number must be 10 digits starting with 6-9") String mobileNumber,
    @Size(min = 8, max = 72, message = "Password must be 8-72 characters") String password) {}
