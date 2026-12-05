package com.example.Spring_Security_Day1.service;

import com.example.Spring_Security_Day1.dto.EmployeeResponse;
import com.example.Spring_Security_Day1.dto.RegisterDTO;
import com.example.Spring_Security_Day1.entity.Employee;
import com.example.Spring_Security_Day1.entity.Role;
import com.example.Spring_Security_Day1.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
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

    // Day-2: first ADMIN account, read from application.properties
    @Value("${app.admin.email}")
    private String adminEmail;
    @Value("${app.admin.password}")
    private String adminPassword;

    // Day-2: nobody can make themselves ADMIN through the API, so the first ADMIN is created
    // once at startup if it is not in the database yet. That ADMIN then promotes people to HR.
    @EventListener(ApplicationReadyEvent.class)
    public void createAdminIfMissing() {
        if (!repo.existsByEmail(adminEmail)) {
            Employee admin = new Employee();
            admin.setName("Admin");
            admin.setEmail(adminEmail);
            admin.setPassword(encoder.encode(adminPassword));
            admin.setDepartment("Management");
            admin.setRole(Role.ADMIN);
            repo.save(admin);
        }
    }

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
        employee.setRole(Role.EMPLOYEE);                              // the client cannot choose a role
        return EmployeeResponse.from(repo.save(employee));
    }

    // Called by Spring Security on login (and by JwtFilter on every request with a token).
    // "username" is the employee's email.
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return repo.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("Employee not found: " + username));
    }
}
