package com.example.Spring_Security_Day1.dto;

import com.example.Spring_Security_Day1.entity.Employee;
import com.example.Spring_Security_Day1.entity.Role;

import java.math.BigDecimal;

// What the API sends back. We never return the Employee entity itself:
// it holds the password hash and Spring Security fields (authorities, accountNonLocked, ...).
public record EmployeeResponse(Long id, String name, String email, String department,
                               BigDecimal salary, Role role) {

    public static EmployeeResponse from(Employee e) {
        return new EmployeeResponse(e.getId(), e.getName(), e.getEmail(), e.getDepartment(),
                e.getSalary(), e.getRole());
    }
}
