package com.example.Spring_Security_Day1.controller;

import com.example.Spring_Security_Day1.entity.Users;
import com.example.Spring_Security_Day1.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // Any logged-in user (USER or ADMIN)
    @GetMapping("/hello")
    public String hello() {
        return "Hello, World!";
    }

    // Day-2: only ADMIN can list all users; a USER gets 403 Forbidden
    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Users> getAllUsers() {
        return userService.getAllUsers();
    }
}
