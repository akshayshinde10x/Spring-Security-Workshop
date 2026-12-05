package com.example.Spring_Security_Day1.service;

import com.example.Spring_Security_Day1.dto.RegisterDTO;
import com.example.Spring_Security_Day1.entity.Users;
import com.example.Spring_Security_Day1.repository.UserRepository;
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

    private final UserRepository repo;
    private final PasswordEncoder encoder;

    // Day-2: first ADMIN account, read from application.properties
    @Value("${app.admin.email}")
    private String adminEmail;
    @Value("${app.admin.password}")
    private String adminPassword;

    // Day-2: runs once when the app has started - creates the ADMIN if it is not in the database yet
    @EventListener(ApplicationReadyEvent.class)
    public void createAdminIfMissing() {
        if (!repo.existsByEmail(adminEmail)) {
            Users admin = new Users();
            admin.setName("Admin");
            admin.setEmail(adminEmail);
            admin.setPassword(encoder.encode(adminPassword));
            admin.setRole("ADMIN");
            repo.save(admin);
        }
    }

    public Users register(RegisterDTO register) {
        if (repo.existsByEmail(register.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }
        Users user = new Users();
        user.setName(register.getName());
        user.setEmail(register.getEmail());
        user.setPassword(encoder.encode(register.getPassword())); // store the BCrypt hash, not the password
        user.setRole("USER");                                    // the client cannot choose a role
        return repo.save(user);
        // insert into users (name, email, password, role) values (?, ?, ?, ?)
    }

    // Called by Spring Security when the login form is submitted.
    // "username" is whatever was typed in the Username box - here, the user's email.
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return repo.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
    }
}
