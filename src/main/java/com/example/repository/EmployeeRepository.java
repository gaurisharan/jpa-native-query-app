package com.example.repository;

import com.example.dto.DepartmentStatsDTO;
import com.example.dto.EmployeeProjection;
import com.example.dto.EmployeeSummaryDTO;
import com.example.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    
    // ========================================================================
    // 1. BASIC NATIVE QUERY - Returns Entity
    // ========================================================================
    
    @Query(value = "SELECT * FROM employees WHERE department = :department", 
           nativeQuery = true)
    List<Employee> findByDepartmentNative(@Param("department") String department);
    
    @Query(value = "SELECT * FROM employees WHERE email = :email", 
           nativeQuery = true)
    Optional<Employee> findByEmailNative(@Param("email") String email);
    
    @Query(value = "SELECT * FROM employees WHERE is_active = true ORDER BY salary DESC", 
           nativeQuery = true)
    List<Employee> findAllActiveEmployeesOrderedBySalary();
    
    // ========================================================================
    // 2. NATIVE QUERY WITH PROJECTION - Returns DTO Class
    // ========================================================================
    
    @Query(value = """
        SELECT e.id as id, 
               e.first_name as firstName, 
               e.last_name as lastName, 
               e.department as department, 
               e.salary as salary
        FROM employees e 
        WHERE e.salary > :minSalary
        ORDER BY e.salary DESC
        """, 
        nativeQuery = true)
    List<EmployeeSummaryDTO> findEmployeesAboveSalary(@Param("minSalary") BigDecimal minSalary);
    
    // ========================================================================
    // 3. NATIVE QUERY WITH INTERFACE PROJECTION
    // ========================================================================
    
    @Query(value = """
        SELECT e.id, e.first_name as firstName, e.last_name as lastName, 
               e.department, e.salary
        FROM employees e 
        WHERE e.department = :department
        """, 
        nativeQuery = true)
    List<EmployeeProjection> findEmployeeProjectionsByDepartment(@Param("department") String department);
    
    // ========================================================================
    // 4. AGGREGATE QUERIES - Returns DTO with Statistics
    // ========================================================================
    
    @Query(value = """
        SELECT e.department as departmentName,
               COUNT(*) as employeeCount,
               AVG(e.salary) as averageSalary,
               SUM(e.salary) as totalSalary,
               MAX(e.salary) as maxSalary,
               MIN(e.salary) as minSalary
        FROM employees e
        WHERE e.is_active = true
        GROUP BY e.department
        HAVING COUNT(*) > :minEmployees
        ORDER BY averageSalary DESC
        """, 
        nativeQuery = true)
    List<DepartmentStatsDTO> getDepartmentStatistics(@Param("minEmployees") Long minEmployees);
    
    // ========================================================================
    // 5. COMPLEX JOIN QUERIES
    // ========================================================================
    
    @Query(value = """
        SELECT e.* 
        FROM employees e
        INNER JOIN departments d ON e.department = d.name
        WHERE d.location = :location
        AND e.is_active = true
        ORDER BY e.hire_date DESC
        """, 
        nativeQuery = true)
    List<Employee> findEmployeesByDepartmentLocation(@Param("location") String location);
    
    @Query(value = """
        SELECT e.*, d.location as dept_location, d.budget as dept_budget
        FROM employees e
        LEFT JOIN departments d ON e.department = d.name
        WHERE e.salary BETWEEN :minSalary AND :maxSalary
        """, 
        nativeQuery = true)
    List<Object[]> findEmployeesWithDepartmentInfo(
        @Param("minSalary") BigDecimal minSalary,
        @Param("maxSalary") BigDecimal maxSalary
    );
    
    // ========================================================================
    // 6. QUERIES WITH DATE FILTERING
    // ========================================================================
    
    @Query(value = """
        SELECT * FROM employees 
        WHERE hire_date BETWEEN :startDate AND :endDate
        ORDER BY hire_date ASC
        """, 
        nativeQuery = true)
    List<Employee> findEmployeesHiredBetween(
        @Param("startDate") LocalDate startDate,
        @Param("endDate") LocalDate endDate
    );
    
    @Query(value = """
        SELECT * FROM employees 
        WHERE YEAR(hire_date) = :year
        AND is_active = true
        """, 
        nativeQuery = true)
    List<Employee> findEmployeesHiredInYear(@Param("year") int year);
    
    // ========================================================================
    // 7. QUERIES WITH LIKE/PATTERN MATCHING
    // ========================================================================
    
    @Query(value = """
        SELECT * FROM employees 
        WHERE LOWER(first_name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
        OR LOWER(last_name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
        OR LOWER(email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
        """, 
        nativeQuery = true)
    List<Employee> searchEmployees(@Param("searchTerm") String searchTerm);
    
    // ========================================================================
    // 8. SCALAR VALUE QUERIES
    // ========================================================================
    
    @Query(value = "SELECT COUNT(*) FROM employees WHERE department = :department", 
           nativeQuery = true)
    Long countByDepartmentNative(@Param("department") String department);
    
    @Query(value = "SELECT AVG(salary) FROM employees WHERE department = :department", 
           nativeQuery = true)
    BigDecimal getAverageSalaryByDepartment(@Param("department") String department);
    
    @Query(value = "SELECT MAX(salary) FROM employees", 
           nativeQuery = true)
    BigDecimal getMaxSalary();
    
    // ========================================================================
    // 9. SUBQUERY EXAMPLES
    // ========================================================================
    
    @Query(value = """
        SELECT * FROM employees 
        WHERE salary > (
            SELECT AVG(salary) FROM employees WHERE department = :department
        )
        AND department = :department
        ORDER BY salary DESC
        """, 
        nativeQuery = true)
    List<Employee> findEmployeesAboveDepartmentAverage(@Param("department") String department);
    
    @Query(value = """
        SELECT * FROM employees e1
        WHERE salary = (
            SELECT MAX(salary) FROM employees e2 
            WHERE e2.department = e1.department
        )
        """, 
        nativeQuery = true)
    List<Employee> findTopEarnersByDepartment();
    
    // ========================================================================
    // 10. PAGINATION WITH NATIVE QUERY
    // ========================================================================
    
    @Query(value = """
        SELECT * FROM employees 
        WHERE department = :department
        ORDER BY salary DESC
        LIMIT :limit OFFSET :offset
        """, 
        nativeQuery = true)
    List<Employee> findEmployeesByDepartmentPaginated(
        @Param("department") String department,
        @Param("limit") int limit,
        @Param("offset") int offset
    );
    
    // ========================================================================
    // 11. MULTIPLE DEPARTMENTS QUERY
    // ========================================================================
    // Note: Named native queries are defined in the Entity class (@NamedNativeQuery)
    // but we won't use them here to avoid duplication
    
    // ========================================================================
    // 12. CUSTOM RESULT MAPPING - Returns Map
    // ========================================================================
    
    @Query(value = """
        SELECT first_name, last_name, department, salary 
        FROM employees 
        WHERE id = :id
        """, 
        nativeQuery = true)
    Map<String, Object> getEmployeeAsMap(@Param("id") Long id);
    
    // ========================================================================
    // 13. IN CLAUSE WITH NATIVE QUERY
    // ========================================================================
    
    @Query(value = """
        SELECT * FROM employees 
        WHERE department IN (:departments)
        AND is_active = true
        ORDER BY department, last_name
        """, 
        nativeQuery = true)
    List<Employee> findByDepartmentsIn(@Param("departments") List<String> departments);
    
    // ========================================================================
    // 14. CASE STATEMENT IN NATIVE QUERY
    // ========================================================================
    
    @Query(value = """
        SELECT e.id, e.first_name, e.last_name, e.salary,
               CASE 
                   WHEN e.salary < 50000 THEN 'Junior'
                   WHEN e.salary < 80000 THEN 'Mid-Level'
                   WHEN e.salary < 120000 THEN 'Senior'
                   ELSE 'Executive'
               END as level
        FROM employees e
        WHERE e.is_active = true
        """, 
        nativeQuery = true)
    List<Object[]> getEmployeesWithLevels();
}
