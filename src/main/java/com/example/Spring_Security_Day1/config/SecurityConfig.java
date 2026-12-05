package com.example.Spring_Security_Day1.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Passwords are stored in the database as BCrypt hashes, never as plain text
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // /register is called from Postman/Swagger (no CSRF token), so CSRF is off for that URL only
                .csrf(csrf -> csrf.ignoringRequestMatchers("/register"))
                .authorizeHttpRequests(auth -> auth
                        // /error stays open so error responses (e.g. 409 duplicate email) are not turned into a login redirect
                        .requestMatchers("/register", "/error").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .anyRequest().authenticated()
                )
                // Spring Security's default login page: GET /login shows it, POST /login checks the credentials.
                // After login, go back to the page that was asked for - or to my profile if none.
                .formLogin(form -> form.defaultSuccessUrl("/employees/me"))
                // Default logout: /logout, then back to /login?logout
                .logout(Customizer.withDefaults());

        return http.build();
    }

    // Checks the username/password from the login form against the database:
    // 1. loads the user through our UserDetailsService (AuthService -> DB lookup by email)
    // 2. compares the typed password with the stored BCrypt hash
    @Bean
    public AuthenticationProvider authenticationProvider(UserDetailsService userDetailsService,
                                                         PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }
}
