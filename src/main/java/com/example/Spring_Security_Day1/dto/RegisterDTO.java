package com.example.Spring_Security_Day1.dto;

import lombok.Data;

import java.math.BigDecimal;

// Body of POST /register (the joining form).
// No "role" field: a new joiner cannot choose their own role - everyone starts as EMPLOYEE.
@Data
public class RegisterDTO {
    private String name;
    private String email;
    private String password;
    private String department;
    private BigDecimal salary;
}
