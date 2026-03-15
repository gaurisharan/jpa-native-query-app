package com.example.controller;

import com.example.dto.DepartmentStatsDTO;
import com.example.dto.EmployeeProjection;
import com.example.dto.EmployeeSummaryDTO;
import com.example.entity.Employee;
import com.example.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {
    
    private final EmployeeService employeeService;
    
    /**
     * GET /api/employees/department/{department}
     * Example: /api/employees/department/Engineering
     */
    @GetMapping("/department/{department}")
    public ResponseEntity<List<Employee>> getEmployeesByDepartment(
            @PathVariable String department) {
        List<Employee> employees = employeeService.getEmployeesByDepartment(department);
        return ResponseEntity.ok(employees);
    }
    
    /**
     * GET /api/employees/high-earners?minSalary=80000
     */
    @GetMapping("/high-earners")
    public ResponseEntity<List<EmployeeSummaryDTO>> getHighEarners(
            @RequestParam BigDecimal minSalary) {
        List<EmployeeSummaryDTO> employees = employeeService.getHighEarners(minSalary);
        return ResponseEntity.ok(employees);
    }
    
    /**
     * GET /api/employees/projections/{department}
     */
    @GetMapping("/projections/{department}")
    public ResponseEntity<List<EmployeeProjection>> getEmployeeProjections(
            @PathVariable String department) {
        List<EmployeeProjection> projections = employeeService.getEmployeeProjections(department);
        return ResponseEntity.ok(projections);
    }
    
    /**
     * GET /api/employees/department-stats?minEmployees=5
     */
    @GetMapping("/department-stats")
    public ResponseEntity<List<DepartmentStatsDTO>> getDepartmentStatistics(
            @RequestParam(defaultValue = "1") Long minEmployees) {
        List<DepartmentStatsDTO> stats = employeeService.getDepartmentStatistics(minEmployees);
        return ResponseEntity.ok(stats);
    }
    
    /**
     * GET /api/employees/location/{location}
     */
    @GetMapping("/location/{location}")
    public ResponseEntity<List<Employee>> getEmployeesByLocation(
            @PathVariable String location) {
        List<Employee> employees = employeeService.getEmployeesByLocation(location);
        return ResponseEntity.ok(employees);
    }
    
    /**
     * GET /api/employees/hired-between?start=2023-01-01&end=2023-12-31
     */
    @GetMapping("/hired-between")
    public ResponseEntity<List<Employee>> getEmployeesHiredInDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        List<Employee> employees = employeeService.getEmployeesHiredInDateRange(start, end);
        return ResponseEntity.ok(employees);
    }
    
    /**
     * GET /api/employees/search?term=john
     */
    @GetMapping("/search")
    public ResponseEntity<List<Employee>> searchEmployees(
            @RequestParam String term) {
        List<Employee> employees = employeeService.searchEmployees(term);
        return ResponseEntity.ok(employees);
    }
    
    /**
     * GET /api/employees/average-salary/{department}
     */
    @GetMapping("/average-salary/{department}")
    public ResponseEntity<BigDecimal> getAverageSalary(
            @PathVariable String department) {
        BigDecimal avgSalary = employeeService.getAverageSalary(department);
        return ResponseEntity.ok(avgSalary);
    }
    
    /**
     * GET /api/employees/above-average/{department}
     */
    @GetMapping("/above-average/{department}")
    public ResponseEntity<List<Employee>> getAboveAverageEmployees(
            @PathVariable String department) {
        List<Employee> employees = employeeService.getAboveAverageEmployees(department);
        return ResponseEntity.ok(employees);
    }
    
    /**
     * GET /api/employees/paginated?department=Engineering&page=0&size=10
     */
    @GetMapping("/paginated")
    public ResponseEntity<List<Employee>> getEmployeesPaginated(
            @RequestParam String department,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        List<Employee> employees = employeeService.getEmployeesPaginated(department, page, size);
        return ResponseEntity.ok(employees);
    }
    
    /**
     * GET /api/employees/as-map/{id}
     */
    @GetMapping("/as-map/{id}")
    public ResponseEntity<Map<String, Object>> getEmployeeAsMap(
            @PathVariable Long id) {
        Map<String, Object> employeeMap = employeeService.getEmployeeAsMap(id);
        return ResponseEntity.ok(employeeMap);
    }
    
    /**
     * GET /api/employees/by-departments?departments=Engineering,Sales,HR
     */
    @GetMapping("/by-departments")
    public ResponseEntity<List<Employee>> getEmployeesByDepartments(
            @RequestParam List<String> departments) {
        List<Employee> employees = employeeService.getEmployeesByDepartments(departments);
        return ResponseEntity.ok(employees);
    }
    
    /**
     * POST /api/employees
     */
    @PostMapping
    public ResponseEntity<Employee> createEmployee(@RequestBody Employee employee) {
        Employee created = employeeService.createEmployee(employee);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    /**
     * GET /api/employees/email/{email}
     */
    @GetMapping("/email/{email}")
    public ResponseEntity<Employee> findByEmail(@PathVariable String email) {
        return employeeService.findByEmail(email)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
