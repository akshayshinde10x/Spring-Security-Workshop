package com.example.Spring_Security_Day1.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

// One table for the HR portal: every employee is also a login account.
// Implementing UserDetails lets Spring Security use this class directly as the logged-in user.
// @Getter/@Setter instead of @Data: on a JPA entity @Data's equals/hashCode use every field,
// and its toString() would print the password hash into logs.
@Getter
@Setter
@Entity
public class Employee implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true, nullable = false)
    private String email;           // used as the login "username"

    private String password;        // BCrypt hash, never the real password

    private String department;

    private BigDecimal salary;      // BigDecimal, not double: money must not have rounding errors

    @Enumerated(EnumType.STRING)    // Day-2: store "HR", not 1 - adding a role later won't shift the numbers
    private Role role;

    // Spring Security checks hasRole('HR') against the authority "ROLE_HR"
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getUsername() {
        return email;
    }
}
