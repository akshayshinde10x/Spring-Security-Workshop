package com.example.Spring_Security_Day1.controller;

import com.example.Spring_Security_Day1.dto.EmployeeResponse;
import com.example.Spring_Security_Day1.entity.Employee;
import com.example.Spring_Security_Day1.entity.Role;
import com.example.Spring_Security_Day1.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    // Anyone logged in: my own profile. @AuthenticationPrincipal is the Employee that JwtFilter loaded.
    @GetMapping("/me")
    public EmployeeResponse me(@AuthenticationPrincipal Employee me) {
        return EmployeeResponse.from(me);
    }

    // Problem: any employee could see everyone's salary. Now only HR and ADMIN can (EMPLOYEE -> 403).
    @GetMapping
    @PreAuthorize("hasAnyRole('HR', 'ADMIN')")
    public List<EmployeeResponse> findAll() {
        return employeeService.findAll();
    }

    // Problem: an employee opened /employees/42 and saw a colleague's salary.
    // HR/ADMIN can open anyone; an EMPLOYEE only their own id (ownership check).
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('HR', 'ADMIN') or #id == authentication.principal.id")
    public EmployeeResponse findById(@PathVariable Long id) {
        return employeeService.findById(id);
    }

    // Only ADMIN decides who becomes HR, e.g. PATCH /employees/5/role?role=HR
    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public EmployeeResponse changeRole(@PathVariable Long id, @RequestParam Role role) {
        return employeeService.changeRole(id, role);
    }

    // Problem: an employee called the delete API and removed a colleague. Now only ADMIN can.
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        employeeService.delete(id);
    }
}
