package com.example.service;

import com.example.dto.DepartmentStatsDTO;
import com.example.dto.EmployeeProjection;
import com.example.dto.EmployeeSummaryDTO;
import com.example.entity.Employee;
import com.example.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class EmployeeService {
    
    private final EmployeeRepository employeeRepository;
    
    /**
     * Demonstrates basic native query returning entities
     */
    public List<Employee> getEmployeesByDepartment(String department) {
        log.info("Fetching employees for department: {}", department);
        return employeeRepository.findByDepartmentNative(department);
    }
    
    /**
     * Demonstrates native query with DTO projection
     */
    public List<EmployeeSummaryDTO> getHighEarners(BigDecimal minSalary) {
        log.info("Fetching employees with salary above: {}", minSalary);
        return employeeRepository.findEmployeesAboveSalary(minSalary);
    }
    
    /**
     * Demonstrates interface-based projection
     */
    public List<EmployeeProjection> getEmployeeProjections(String department) {
        log.info("Fetching employee projections for department: {}", department);
        return employeeRepository.findEmployeeProjectionsByDepartment(department);
    }
    
    /**
     * Demonstrates aggregate query with statistics
     */
    public List<DepartmentStatsDTO> getDepartmentStatistics(Long minEmployees) {
        log.info("Fetching department statistics with minimum {} employees", minEmployees);
        return employeeRepository.getDepartmentStatistics(minEmployees);
    }
    
    /**
     * Demonstrates complex join query
     */
    public List<Employee> getEmployeesByLocation(String location) {
        log.info("Fetching employees by location: {}", location);
        return employeeRepository.findEmployeesByDepartmentLocation(location);
    }
    
    /**
     * Demonstrates date range query
     */
    public List<Employee> getEmployeesHiredInDateRange(LocalDate start, LocalDate end) {
        log.info("Fetching employees hired between {} and {}", start, end);
        return employeeRepository.findEmployeesHiredBetween(start, end);
    }
    
    /**
     * Demonstrates search query with pattern matching
     */
    public List<Employee> searchEmployees(String searchTerm) {
        log.info("Searching employees with term: {}", searchTerm);
        return employeeRepository.searchEmployees(searchTerm);
    }
    
    /**
     * Demonstrates scalar value query
     */
    public BigDecimal getAverageSalary(String department) {
        log.info("Calculating average salary for department: {}", department);
        return employeeRepository.getAverageSalaryByDepartment(department);
    }
    
    /**
     * Demonstrates subquery
     */
    public List<Employee> getAboveAverageEmployees(String department) {
        log.info("Fetching employees above average salary in department: {}", department);
        return employeeRepository.findEmployeesAboveDepartmentAverage(department);
    }
    
    /**
     * Demonstrates pagination
     */
    public List<Employee> getEmployeesPaginated(String department, int page, int size) {
        log.info("Fetching employees for department {} - page {}, size {}", department, page, size);
        int offset = page * size;
        return employeeRepository.findEmployeesByDepartmentPaginated(department, size, offset);
    }
    
    /**
     * Demonstrates Object[] result handling
     */
    public void processEmployeesWithDepartmentInfo(BigDecimal minSalary, BigDecimal maxSalary) {
        log.info("Processing employees with department info");
        List<Object[]> results = employeeRepository.findEmployeesWithDepartmentInfo(minSalary, maxSalary);
        
        for (Object[] row : results) {
            // Extract data from Object array
            // Note: The exact indices depend on your SELECT clause order
            log.info("Processing employee data from Object array");
            // You can cast and use the values as needed
        }
    }
    
    /**
     * Demonstrates Map result handling
     */
    public Map<String, Object> getEmployeeAsMap(Long id) {
        log.info("Fetching employee {} as Map", id);
        return employeeRepository.getEmployeeAsMap(id);
    }
    
    /**
     * Demonstrates IN clause query
     */
    public List<Employee> getEmployeesByDepartments(List<String> departments) {
        log.info("Fetching employees from departments: {}", departments);
        return employeeRepository.findByDepartmentsIn(departments);
    }
    
    /**
     * Create a new employee
     */
    @Transactional
    public Employee createEmployee(Employee employee) {
        log.info("Creating new employee: {}", employee.getEmail());
        return employeeRepository.save(employee);
    }
    
    /**
     * Find employee by email
     */
    public Optional<Employee> findByEmail(String email) {
        log.info("Finding employee by email: {}", email);
        return employeeRepository.findByEmailNative(email);
    }
}
