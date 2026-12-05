package com.example.Spring_Security_Day1.service;

import com.example.Spring_Security_Day1.entity.Users;
import com.example.Spring_Security_Day1.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository repo;

    public List<Users> getAllUsers() {
        return repo.findAll();
        // select * from users
    }
}
