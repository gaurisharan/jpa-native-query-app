package com.example.config;

import com.example.entity.Department;
import com.example.entity.Employee;
import com.example.repository.DepartmentRepository;
import com.example.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {
    
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    
    @Override
    public void run(String... args) throws Exception {
        log.info("Loading sample data...");
        
        // Create Departments
        List<Department> departments = Arrays.asList(
            new Department(null, "Engineering", "San Francisco", 5000000.0),
            new Department(null, "Sales", "New York", 3000000.0),
            new Department(null, "HR", "Chicago", 1000000.0),
            new Department(null, "Marketing", "Los Angeles", 2000000.0),
            new Department(null, "Finance", "Boston", 2500000.0)
        );
        departmentRepository.saveAll(departments);
        log.info("Created {} departments", departments.size());
        
        // Create Employees
        List<Employee> employees = Arrays.asList(
            // Engineering
            new Employee(null, "John", "Doe", "john.doe@company.com", "Engineering", 
                new BigDecimal("95000"), LocalDate.of(2020, 1, 15), true),
            new Employee(null, "Jane", "Smith", "jane.smith@company.com", "Engineering", 
                new BigDecimal("110000"), LocalDate.of(2019, 3, 20), true),
            new Employee(null, "Mike", "Johnson", "mike.johnson@company.com", "Engineering", 
                new BigDecimal("125000"), LocalDate.of(2018, 6, 10), true),
            new Employee(null, "Sarah", "Williams", "sarah.williams@company.com", "Engineering", 
                new BigDecimal("98000"), LocalDate.of(2021, 2, 5), true),
            new Employee(null, "Tom", "Brown", "tom.brown@company.com", "Engineering", 
                new BigDecimal("105000"), LocalDate.of(2020, 9, 12), true),
            
            // Sales
            new Employee(null, "Emily", "Davis", "emily.davis@company.com", "Sales", 
                new BigDecimal("85000"), LocalDate.of(2019, 7, 18), true),
            new Employee(null, "David", "Miller", "david.miller@company.com", "Sales", 
                new BigDecimal("92000"), LocalDate.of(2020, 4, 22), true),
            new Employee(null, "Lisa", "Wilson", "lisa.wilson@company.com", "Sales", 
                new BigDecimal("78000"), LocalDate.of(2021, 8, 30), true),
            new Employee(null, "James", "Moore", "james.moore@company.com", "Sales", 
                new BigDecimal("88000"), LocalDate.of(2019, 11, 5), true),
            
            // HR
            new Employee(null, "Anna", "Taylor", "anna.taylor@company.com", "HR", 
                new BigDecimal("72000"), LocalDate.of(2020, 5, 14), true),
            new Employee(null, "Robert", "Anderson", "robert.anderson@company.com", "HR", 
                new BigDecimal("68000"), LocalDate.of(2021, 1, 20), true),
            new Employee(null, "Maria", "Thomas", "maria.thomas@company.com", "HR", 
                new BigDecimal("75000"), LocalDate.of(2019, 10, 8), true),
            
            // Marketing
            new Employee(null, "Chris", "Jackson", "chris.jackson@company.com", "Marketing", 
                new BigDecimal("80000"), LocalDate.of(2020, 3, 25), true),
            new Employee(null, "Jessica", "White", "jessica.white@company.com", "Marketing", 
                new BigDecimal("85000"), LocalDate.of(2019, 12, 12), true),
            new Employee(null, "Daniel", "Harris", "daniel.harris@company.com", "Marketing", 
                new BigDecimal("77000"), LocalDate.of(2021, 6, 18), true),
            
            // Finance
            new Employee(null, "Karen", "Martin", "karen.martin@company.com", "Finance", 
                new BigDecimal("95000"), LocalDate.of(2018, 9, 5), true),
            new Employee(null, "Steven", "Garcia", "steven.garcia@company.com", "Finance", 
                new BigDecimal("102000"), LocalDate.of(2019, 4, 15), true),
            new Employee(null, "Nancy", "Martinez", "nancy.martinez@company.com", "Finance", 
                new BigDecimal("98000"), LocalDate.of(2020, 7, 22), true),
            
            // Inactive employees
            new Employee(null, "Paul", "Robinson", "paul.robinson@company.com", "Engineering", 
                new BigDecimal("90000"), LocalDate.of(2017, 2, 10), false),
            new Employee(null, "Linda", "Clark", "linda.clark@company.com", "Sales", 
                new BigDecimal("82000"), LocalDate.of(2018, 5, 20), false)
        );
        
        employeeRepository.saveAll(employees);
        log.info("Created {} employees", employees.size());
        
        log.info("Sample data loaded successfully!");
    }
}
