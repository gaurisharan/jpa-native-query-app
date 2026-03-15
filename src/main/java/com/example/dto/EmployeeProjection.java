package com.example.dto;

import java.math.BigDecimal;

/**
 * Interface-based projection for employee data
 * Spring Data JPA will automatically create implementation
 */
public interface EmployeeProjection {
    Long getId();
    String getFirstName();
    String getLastName();
    String getDepartment();
    BigDecimal getSalary();
    
    // Computed property using SpEL (Spring Expression Language)
    default String getFullName() {
        return getFirstName() + " " + getLastName();
    }
}
