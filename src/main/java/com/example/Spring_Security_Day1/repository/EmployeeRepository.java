package com.example.Spring_Security_Day1.repository;

import com.example.Spring_Security_Day1.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // Spring Data builds the SQL from the method name
    Optional<Employee> findByEmail(String email);
    // select * from employee where email = ?1

    boolean existsByEmail(String email);
    // select count(*) > 0 from employee where email = ?1
}
