package com.example.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for department statistics
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentStatsDTO {
    private String departmentName;
    private Long employeeCount;
    private BigDecimal averageSalary;
    private BigDecimal totalSalary;
    private BigDecimal maxSalary;
    private BigDecimal minSalary;
}
