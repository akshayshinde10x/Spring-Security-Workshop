package com.example.Spring_Security_Day1.service;

import com.example.Spring_Security_Day1.dto.EmployeeResponse;
import com.example.Spring_Security_Day1.dto.RegisterDTO;
import com.example.Spring_Security_Day1.entity.Employee;
import com.example.Spring_Security_Day1.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor // constructor injection for the final fields below
public class AuthService implements UserDetailsService {

    private final EmployeeRepository repo;
    private final PasswordEncoder encoder;

    public EmployeeResponse register(RegisterDTO register) {
        if (repo.existsByEmail(register.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }
        Employee employee = new Employee();
        employee.setName(register.getName());
        employee.setEmail(register.getEmail());
        employee.setPassword(encoder.encode(register.getPassword())); // store the BCrypt hash, not the password
        employee.setDepartment(register.getDepartment());
        employee.setSalary(register.getSalary());
        employee.setRole("EMPLOYEE");                                 // the client cannot choose a role
        return EmployeeResponse.from(repo.save(employee));
    }

    // Called by Spring Security when someone logs in.
    // "username" is whatever was typed in the Username box - here, the employee's email.
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return repo.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("Employee not found: " + username));
    }
}
