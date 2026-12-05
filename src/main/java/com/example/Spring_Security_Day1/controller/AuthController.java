package com.example.Spring_Security_Day1.controller;

import com.example.Spring_Security_Day1.dto.EmployeeResponse;
import com.example.Spring_Security_Day1.dto.LoginDTO;
import com.example.Spring_Security_Day1.dto.RegisterDTO;
import com.example.Spring_Security_Day1.service.AuthService;
import com.example.Spring_Security_Day1.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor // constructor injection: Lombok generates a constructor for the final fields
public class AuthController {

    private final AuthService authService;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    // A new joiner creates their account (always role EMPLOYEE)
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse register(@RequestBody RegisterDTO register) {
        return authService.register(register);
    }

    // Day-2: the React/mobile app sends email + password once and gets a JWT back.
    // A wrong email or password throws BadCredentialsException -> 401 (see GlobalExceptionHandler).
    @PostMapping("/auth/login")
    public Map<String, Object> login(@RequestBody LoginDTO login) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(login.getEmail(), login.getPassword()));
        String token = jwtService.generateToken((UserDetails) auth.getPrincipal());
        return Map.of("token", token, "expiresIn", jwtService.getExpirationTime());
    }
}
