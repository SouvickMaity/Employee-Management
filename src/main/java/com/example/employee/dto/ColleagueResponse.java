package com.example.employee.dto;

import com.example.employee.entity.Employee;

public record ColleagueResponse(Long id, String name, String email, String mobileNumber, String designation) {
    public static ColleagueResponse from(Employee e) {
        return new ColleagueResponse(e.getId(), e.getName(), e.getEmail(), e.getMobileNumber(), e.getDesignation());
    }
}
