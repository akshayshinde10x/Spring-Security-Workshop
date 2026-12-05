package com.example.Spring_Security_Day1.controller;

import com.example.Spring_Security_Day1.dto.EmployeeResponse;
import com.example.Spring_Security_Day1.entity.Employee;
import com.example.Spring_Security_Day1.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    // My own profile. @AuthenticationPrincipal gives us the logged-in Employee
    // (the object AuthService.loadUserByUsername returned at login).
    @GetMapping("/me")
    public EmployeeResponse me(@AuthenticationPrincipal Employee me) {
        return EmployeeResponse.from(me);
    }

    // Day-1 problem solved: strangers can no longer see this list - you must log in first.
    // Problem still open: ANY logged-in employee can see everyone's salary. Fixed with roles on Day-2.
    @GetMapping
    public List<EmployeeResponse> findAll() {
        return employeeService.findAll();
    }
}
