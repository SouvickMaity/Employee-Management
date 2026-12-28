package com.example.employee.dto;

import com.example.employee.entity.Employee;
import com.example.employee.entity.EmployeeStatus;
import com.example.employee.entity.Role;
import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeResponse(Long id, String name, String email, String mobileNumber,
        String department, String designation, BigDecimal salary,
        LocalDate joiningDate, EmployeeStatus status, Role role) {

    public static EmployeeResponse from(Employee e) {
        return new EmployeeResponse(e.getId(), e.getName(), e.getEmail(), e.getMobileNumber(),
                e.getDepartment(), e.getDesignation(), e.getSalary(),
                e.getJoiningDate(), e.getStatus(), e.getRole());
    }
}
