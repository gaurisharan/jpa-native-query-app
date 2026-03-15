package com.example;

import com.example.dto.DepartmentStatsDTO;
import com.example.dto.EmployeeProjection;
import com.example.dto.EmployeeSummaryDTO;
import com.example.entity.Employee;
import com.example.repository.EmployeeRepository;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Slf4j
class NativeQueryDemonstrationTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Test
    void testBasicNativeQueryReturningEntities() {
        log.info("=== TEST 1: Basic Native Query - Returns Entities ===");

        List<Employee> engineers = employeeRepository.findByDepartmentNative("Engineering");

        log.info("Found {} engineers", engineers.size());
        engineers.forEach(emp ->
                log.info("Employee: {} {} - Salary: {}",
                        emp.getFirstName(), emp.getLastName(), emp.getSalary())
        );

        assertThat(engineers).isNotEmpty();
        assertThat(engineers).allMatch(emp -> "Engineering".equals(emp.getDepartment()));
    }

    @Test
    void testFindByEmailNative() {
        log.info("=== TEST 2: Find Single Entity by Email ===");

        Optional<Employee> employee = employeeRepository.findByEmailNative("john.doe@company.com");

        assertThat(employee).isPresent();
        employee.ifPresent(emp ->
                log.info("Found: {} {} - {}", emp.getFirstName(), emp.getLastName(), emp.getEmail())
        );
    }

    @Test
    void testNativeQueryWithDTOProjection() {
        log.info("=== TEST 3: Native Query with DTO Projection ===");

        BigDecimal minSalary = new BigDecimal("90000");
        List<EmployeeSummaryDTO> highEarners = employeeRepository.findEmployeesAboveSalary(minSalary);

        log.info("Found {} high earners (salary > {})", highEarners.size(), minSalary);
        highEarners.forEach(dto ->
                log.info("DTO: {} - {} - ${}", dto.getFullName(), dto.getDepartment(), dto.getSalary())
        );

        assertThat(highEarners).isNotEmpty();
        assertThat(highEarners).allMatch(dto -> dto.getSalary().compareTo(minSalary) > 0);
    }

    @Test
    void testInterfaceBasedProjection() {
        log.info("=== TEST 4: Interface-Based Projection ===");

        List<EmployeeProjection> projections =
                employeeRepository.findEmployeeProjectionsByDepartment("Engineering");

        log.info("Found {} engineering projections", projections.size());
        projections.forEach(proj ->
                log.info("Projection: {} - {} - ${}",
                        proj.getFullName(), proj.getDepartment(), proj.getSalary())
        );

        assertThat(projections).isNotEmpty();
    }

    @Test
    void testAggregateQueryWithStatistics() {
        log.info("=== TEST 5: Aggregate Query - Department Statistics ===");

        List<DepartmentStatsDTO> stats = employeeRepository.getDepartmentStatistics(3L);

        log.info("Found {} departments with 3+ employees", stats.size());
        stats.forEach(stat -> {
            log.info("Department: {}", stat.getDepartmentName());
            log.info("  Employee Count: {}", stat.getEmployeeCount());
            log.info("  Average Salary: ${}", stat.getAverageSalary());
            log.info("  Total Salary: ${}", stat.getTotalSalary());
            log.info("  Max Salary: ${}", stat.getMaxSalary());
            log.info("  Min Salary: ${}", stat.getMinSalary());
        });

        assertThat(stats).isNotEmpty();
    }

    @Test
    void testComplexJoinQuery() {
        log.info("=== TEST 6: Complex Join Query ===");

        List<Employee> employees =
                employeeRepository.findEmployeesByDepartmentLocation("San Francisco");

        log.info("Found {} employees in San Francisco", employees.size());
        employees.forEach(emp ->
                log.info("Employee: {} {} - {}",
                        emp.getFirstName(), emp.getLastName(), emp.getDepartment())
        );

        assertThat(employees).isNotEmpty();
    }

    @Test
    void testDateRangeQuery() {
        log.info("=== TEST 7: Date Range Query ===");

        LocalDate startDate = LocalDate.of(2020, 1, 1);
        LocalDate endDate = LocalDate.of(2020, 12, 31);

        List<Employee> employees =
                employeeRepository.findEmployeesHiredBetween(startDate, endDate);

        log.info("Found {} employees hired in 2020", employees.size());
        employees.forEach(emp ->
                log.info("Hired: {} - {} {}",
                        emp.getHireDate(), emp.getFirstName(), emp.getLastName())
        );

        assertThat(employees).isNotEmpty();
    }

    @Test
    void testEmployeesHiredInYear() {
        log.info("=== TEST 8: Employees Hired in Specific Year ===");

        List<Employee> employees = employeeRepository.findEmployeesHiredInYear(2019);

        log.info("Found {} employees hired in 2019", employees.size());
        employees.forEach(emp ->
                log.info("Hired: {} - {} {}",
                        emp.getHireDate(), emp.getFirstName(), emp.getLastName())
        );

        assertThat(employees).isNotEmpty();
    }

    @Test
    void testSearchQuery() {
        log.info("=== TEST 9: Search Query with Pattern Matching ===");

        List<Employee> employees = employeeRepository.searchEmployees("john");

        log.info("Found {} employees matching 'john'", employees.size());
        employees.forEach(emp ->
                log.info("Match: {} {} - {}",
                        emp.getFirstName(), emp.getLastName(), emp.getEmail())
        );

        assertThat(employees).isNotEmpty();
    }

    @Test
    void testScalarValueQueries() {
        log.info("=== TEST 10: Scalar Value Queries ===");

        Long count = employeeRepository.countByDepartmentNative("Engineering");
        log.info("Engineering employee count: {}", count);
        assertThat(count).isPositive();

        BigDecimal avgSalary = employeeRepository.getAverageSalaryByDepartment("Engineering");
        log.info("Engineering average salary: ${}", avgSalary);
        assertThat(avgSalary).isNotNull();

        BigDecimal maxSalary = employeeRepository.getMaxSalary();
        log.info("Maximum salary across all employees: ${}", maxSalary);
        assertThat(maxSalary).isNotNull();
    }

    @Test
    void testSubquery() {
        log.info("=== TEST 11: Subquery - Above Department Average ===");

        List<Employee> employees =
                employeeRepository.findEmployeesAboveDepartmentAverage("Engineering");

        log.info("Found {} engineers above department average", employees.size());
        employees.forEach(emp ->
                log.info("Above Average: {} {} - ${}",
                        emp.getFirstName(), emp.getLastName(), emp.getSalary())
        );

        assertThat(employees).isNotEmpty();
    }

    @Test
    void testTopEarnersByDepartment() {
        log.info("=== TEST 12: Top Earners by Department ===");

        List<Employee> topEarners = employeeRepository.findTopEarnersByDepartment();

        log.info("Found {} top earners (one per department)", topEarners.size());
        topEarners.forEach(emp ->
                log.info("Top Earner: {} - {} {} - ${}",
                        emp.getDepartment(), emp.getFirstName(), emp.getLastName(), emp.getSalary())
        );

        assertThat(topEarners).isNotEmpty();
    }

    @Test
    void testPagination() {
        log.info("=== TEST 13: Pagination ===");

        int limit = 3;
        int offset = 0;

        List<Employee> page1 = employeeRepository.findEmployeesByDepartmentPaginated(
                "Engineering", limit, offset);

        log.info("Page 1 (limit={}, offset={}): {} employees", limit, offset, page1.size());
        page1.forEach(emp ->
                log.info("  {} {} - ${}", emp.getFirstName(), emp.getLastName(), emp.getSalary())
        );

        assertThat(page1).hasSizeLessThanOrEqualTo(limit);
    }

    @Test
    void testInClause() {
        log.info("=== TEST 14: IN Clause Query ===");

        List<String> departments = Arrays.asList("Engineering", "Sales", "Finance");
        List<Employee> employees = employeeRepository.findByDepartmentsIn(departments);

        log.info("Found {} employees in specified departments", employees.size());
        employees.forEach(emp ->
                log.info("{} - {} {}", emp.getDepartment(), emp.getFirstName(), emp.getLastName())
        );

        assertThat(employees).isNotEmpty();
        assertThat(employees).allMatch(emp -> departments.contains(emp.getDepartment()));
    }

    @Test
    void testMapResult() {
        log.info("=== TEST 15: Map Result ===");

        // First get an employee ID
        List<Employee> employees = employeeRepository.findByDepartmentNative("Engineering");
        if (!employees.isEmpty()) {
            Long employeeId = employees.get(0).getId();

            Map<String, Object> employeeMap = employeeRepository.getEmployeeAsMap(employeeId);

            log.info("Employee as Map:");
            employeeMap.forEach((key, value) ->
                    log.info("  {} = {}", key, value)
            );

            assertThat(employeeMap).isNotEmpty();
        }
    }

    @Test
    void testObjectArrayResult() {
        log.info("=== TEST 16: Object Array Result ===");

        List<Object[]> results = employeeRepository.findEmployeesWithDepartmentInfo(
                new BigDecimal("70000"), new BigDecimal("100000"));

        log.info("Found {} employees with department info", results.size());

        for (Object[] row : results) {
            // The exact structure depends on your JOIN query
            // This demonstrates how to handle Object[] results
            log.info("Row with {} columns", row.length);
            if (row.length > 0 && row[0] instanceof Employee) {
                Employee emp = (Employee) row[0];
                log.info("  Employee: {} {}", emp.getFirstName(), emp.getLastName());
            }
        }

        assertThat(results).isNotEmpty();
    }

    @Test
    void testCaseStatementQuery() {
        log.info("=== TEST 17: CASE Statement in Query ===");

        List<Object[]> results = employeeRepository.getEmployeesWithLevels();

        log.info("Found {} employees with level classification", results.size());

        for (Object[] row : results) {
            if (row.length >= 5) {
                String firstName = (String) row[1];
                String lastName = (String) row[2];
                BigDecimal salary = (BigDecimal) row[3];
                String level = (String) row[4];

                log.info("{} {} - ${} - Level: {}", firstName, lastName, salary, level);
            }
        }

        assertThat(results).isNotEmpty();
    }

    @Test
    void testActiveEmployeesOrderedBySalary() {
        log.info("=== TEST 18: Active Employees Ordered by Salary ===");

        List<Employee> employees = employeeRepository.findAllActiveEmployeesOrderedBySalary();

        log.info("Found {} active employees", employees.size());
        employees.stream().limit(5).forEach(emp ->
                log.info("  {} {} - ${}", emp.getFirstName(), emp.getLastName(), emp.getSalary())
        );

        assertThat(employees).isNotEmpty();
        assertThat(employees).allMatch(Employee::getIsActive);
    }
}
