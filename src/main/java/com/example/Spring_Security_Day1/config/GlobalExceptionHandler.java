package com.example.Spring_Security_Day1.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AccountStatusException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

// Turns security exceptions thrown inside controllers into clean JSON (RFC 7807 "problem detail").
// There is deliberately no catch-all Exception handler: it would turn errors that already have the
// right status (e.g. 409 "Email already registered") into 500.
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Wrong email or password on POST /auth/login
    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleBadCredentials(BadCredentialsException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.getMessage());
        detail.setProperty("description", "The username or password is incorrect");
        return detail;
    }

    // Account disabled, locked or expired
    @ExceptionHandler(AccountStatusException.class)
    public ProblemDetail handleAccountStatus(AccountStatusException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, ex.getMessage());
        detail.setProperty("description", "The account is locked");
        return detail;
    }

    // Logged in, but the role is not allowed (e.g. an EMPLOYEE calling an HR-only endpoint)
    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(AccessDeniedException ex) {
        ProblemDetail detail = ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, ex.getMessage());
        detail.setProperty("description", "You are not authorized to access this resource");
        return detail;
    }
}
