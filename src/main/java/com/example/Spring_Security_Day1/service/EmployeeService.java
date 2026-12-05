package com.example.Spring_Security_Day1.service;

import com.example.Spring_Security_Day1.dto.EmployeeResponse;
import com.example.Spring_Security_Day1.entity.Employee;
import com.example.Spring_Security_Day1.entity.Role;
import com.example.Spring_Security_Day1.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository repo;

    public List<EmployeeResponse> findAll() {
        return repo.findAll().stream().map(EmployeeResponse::from).toList();
    }

    public EmployeeResponse findById(Long id) {
        return EmployeeResponse.from(getOrThrow(id));
    }

    // Day-2: ADMIN promotes an employee to HR (or back)
    public EmployeeResponse changeRole(Long id, Role role) {
        Employee employee = getOrThrow(id);
        employee.setRole(role);
        return EmployeeResponse.from(repo.save(employee));
    }

    public void delete(Long id) {
        repo.delete(getOrThrow(id));
    }

    private Employee getOrThrow(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found: " + id));
    }
}
