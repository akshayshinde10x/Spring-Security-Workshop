package com.example.Spring_Security_Day1.controller;

import com.example.Spring_Security_Day1.dto.EmployeeResponse;
import com.example.Spring_Security_Day1.dto.RegisterDTO;
import com.example.Spring_Security_Day1.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor // constructor injection: Lombok generates a constructor for the final field
public class AuthController {

    private final AuthService authService;

    // A new joiner creates their account (role EMPLOYEE). Login itself is Spring Security's form at /login.
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse register(@RequestBody RegisterDTO register) {
        return authService.register(register);
    }
}
