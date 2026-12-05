package com.example.Spring_Security_Day1.entity;

// Day-2: the only roles that exist. An enum instead of a String means a typo like "ADMN"
// cannot be saved, and PATCH /employees/{id}/role?role=XYZ is rejected with 400.
public enum Role {
    EMPLOYEE,   // sees only their own profile
    HR,         // sees every employee, including salaries
    ADMIN       // HR rights + change roles + delete employees
}
