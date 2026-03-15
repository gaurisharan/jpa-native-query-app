package com.example.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for employee summary information
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeSummaryDTO {
    private Long id;
    private String fullName;
    private String department;
    private BigDecimal salary;
    
    // Constructor for native query projection
    public EmployeeSummaryDTO(Long id, String firstName, String lastName, String department, BigDecimal salary) {
        this.id = id;
        this.fullName = firstName + " " + lastName;
        this.department = department;
        this.salary = salary;
    }
}
