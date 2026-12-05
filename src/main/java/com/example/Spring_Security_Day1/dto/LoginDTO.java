package com.example.Spring_Security_Day1.dto;

import lombok.Data;

// Day-2: body of POST /auth/login
@Data
public class LoginDTO {
    private String email;
    private String password;
}
