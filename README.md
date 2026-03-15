# Spring Boot JPA Native Query Demonstration

![Screenshot (2166).png](Screenshot%20%282166%29.png)

![Screenshot (2167).png](Screenshot%20%282167%29.png)

![Screenshot (2164).png](Screenshot%20%282164%29.png)

This project demonstrates various approaches to writing and using JPA native SQL queries in Spring Boot, with different techniques for mapping query results to Java objects.

## Project Overview

This demo application showcases:
- **14+ different native query patterns**
- **Multiple result mapping techniques**
- **Entity, DTO, and Projection mappings**
- **Complex queries with joins, subqueries, and aggregations**
- **Pagination, searching, and filtering**

## Technologies Used

- Spring Boot 3.2.0
- Spring Data JPA
- H2 In-Memory Database
- Lombok
- JUnit 5 for testing

## Project Structure

```
src/
├── main/
│   ├── java/com/example/
│   │   ├── entity/           # JPA Entities
│   │   │   ├── Employee.java
│   │   │   └── Department.java
│   │   ├── repository/       # Repository Layer with Native Queries
│   │   │   ├── EmployeeRepository.java
│   │   │   └── DepartmentRepository.java
│   │   ├── dto/              # Data Transfer Objects
│   │   │   ├── EmployeeSummaryDTO.java
│   │   │   ├── DepartmentStatsDTO.java
│   │   │   └── EmployeeProjection.java (interface)
│   │   ├── service/          # Service Layer
│   │   │   └── EmployeeService.java
│   │   ├── controller/       # REST Controllers
│   │   │   └── EmployeeController.java
│   │   ├── config/           # Configuration
│   │   │   └── DataLoader.java
│   │   └── JpaNativeQueryDemoApplication.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/example/
        └── NativeQueryDemonstrationTest.java
```

## Native Query Techniques Demonstrated

### 1. Basic Native Query - Returns Entities

```java
@Query(value = "SELECT * FROM employees WHERE department = :department", 
       nativeQuery = true)
List<Employee> findByDepartmentNative(@Param("department") String department);
```

**Use Case**: When you want the full entity object with all fields.

### 2. Native Query with DTO Projection

```java
@Query(value = """
    SELECT e.id as id, 
           e.first_name as firstName, 
           e.last_name as lastName, 
           e.department as department, 
           e.salary as salary
    FROM employees e 
    WHERE e.salary > :minSalary
    """, 
    nativeQuery = true)
List<EmployeeSummaryDTO> findEmployeesAboveSalary(@Param("minSalary") BigDecimal minSalary);
```

**Use Case**: When you need only specific fields in a custom DTO format.

### 3. Interface-Based Projection

```java
@Query(value = """
    SELECT e.id, e.first_name as firstName, e.last_name as lastName, 
           e.department, e.salary
    FROM employees e 
    WHERE e.department = :department
    """, 
    nativeQuery = true)
List<EmployeeProjection> findEmployeeProjectionsByDepartment(
    @Param("department") String department);
```

**Use Case**: Spring Data generates the implementation automatically. Great for read-only views.

### 4. Aggregate Queries with Statistics

```java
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
    """, 
    nativeQuery = true)
List<DepartmentStatsDTO> getDepartmentStatistics(@Param("minEmployees") Long minEmployees);
```

**Use Case**: Complex aggregations and group by operations.

### 5. Complex JOIN Queries

```java
@Query(value = """
    SELECT e.* 
    FROM employees e
    INNER JOIN departments d ON e.department = d.name
    WHERE d.location = :location
    """, 
    nativeQuery = true)
List<Employee> findEmployeesByDepartmentLocation(@Param("location") String location);
```

**Use Case**: When you need to join multiple tables.

### 6. Subquery Examples

```java
@Query(value = """
    SELECT * FROM employees 
    WHERE salary > (
        SELECT AVG(salary) FROM employees WHERE department = :department
    )
    AND department = :department
    """, 
    nativeQuery = true)
List<Employee> findEmployeesAboveDepartmentAverage(@Param("department") String department);
```

**Use Case**: Complex filtering based on calculated values.

### 7. Pagination with Native Queries

```java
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
    @Param("offset") int offset);
```

**Use Case**: Manual pagination control with native SQL.

### 8. Search with Pattern Matching

```java
@Query(value = """
    SELECT * FROM employees 
    WHERE LOWER(first_name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
    OR LOWER(last_name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))
    """, 
    nativeQuery = true)
List<Employee> searchEmployees(@Param("searchTerm") String searchTerm);
```

**Use Case**: Full-text search across multiple fields.

### 9. Scalar Value Queries

```java
@Query(value = "SELECT COUNT(*) FROM employees WHERE department = :department", 
       nativeQuery = true)
Long countByDepartmentNative(@Param("department") String department);

@Query(value = "SELECT AVG(salary) FROM employees WHERE department = :department", 
       nativeQuery = true)
BigDecimal getAverageSalaryByDepartment(@Param("department") String department);
```

**Use Case**: When you need a single computed value.

### 10. Object[] Result Mapping

```java
@Query(value = """
    SELECT e.*, d.location as dept_location, d.budget as dept_budget
    FROM employees e
    LEFT JOIN departments d ON e.department = d.name
    """, 
    nativeQuery = true)
List<Object[]> findEmployeesWithDepartmentInfo(
    @Param("minSalary") BigDecimal minSalary,
    @Param("maxSalary") BigDecimal maxSalary);
```

**Use Case**: When result structure is dynamic or complex.

### 11. Map Result

```java
@Query(value = """
    SELECT first_name, last_name, department, salary 
    FROM employees 
    WHERE id = :id
    """, 
    nativeQuery = true)
Map<String, Object> getEmployeeAsMap(@Param("id") Long id);
```

**Use Case**: Dynamic column selection, JSON-like responses.

### 12. IN Clause Queries

```java
@Query(value = """
    SELECT * FROM employees 
    WHERE department IN (:departments)
    AND is_active = true
    """, 
    nativeQuery = true)
List<Employee> findByDepartmentsIn(@Param("departments") List<String> departments);
```

**Use Case**: Filtering by multiple values.

## How to Run

### 1. Clone and Build

```bash
mvn clean install
```

### 2. Run the Application

```bash
mvn spring-boot:run
```

### 3. Access H2 Console

Navigate to: `http://localhost:8080/h2-console`

- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: (leave blank)

### 4. Run Tests

```bash
mvn test
```

The test class `NativeQueryDemonstrationTest` contains 18 comprehensive test cases demonstrating all query patterns.

## API Endpoints

### Employee Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/employees/department/{department}` | Get employees by department |
| GET | `/api/employees/high-earners?minSalary=80000` | Get high earners |
| GET | `/api/employees/projections/{department}` | Get employee projections |
| GET | `/api/employees/department-stats?minEmployees=5` | Get department statistics |
| GET | `/api/employees/location/{location}` | Get employees by location |
| GET | `/api/employees/hired-between?start=2023-01-01&end=2023-12-31` | Get employees by hire date range |
| GET | `/api/employees/search?term=john` | Search employees |
| GET | `/api/employees/average-salary/{department}` | Get average salary |
| GET | `/api/employees/above-average/{department}` | Get above-average earners |
| GET | `/api/employees/paginated?department=Engineering&page=0&size=10` | Paginated results |
| GET | `/api/employees/as-map/{id}` | Get employee as Map |
| GET | `/api/employees/by-departments?departments=Engineering,Sales` | Filter by departments |
| GET | `/api/employees/email/{email}` | Find by email |
| POST | `/api/employees` | Create new employee |

## Sample Data

The application loads sample data on startup:

- **5 Departments**: Engineering, Sales, HR, Marketing, Finance
- **20 Employees** across all departments
- Various salaries, hire dates, and active status

## Key Learnings

### When to Use Native Queries

✅ **Use Native Queries When:**
- Complex SQL operations not supported by JPQL
- Performance optimization needed
- Database-specific features required
- Working with legacy databases
- Complex joins and subqueries

❌ **Avoid Native Queries When:**
- Simple CRUD operations
- Standard queries work with JPQL
- Need database portability
- Type safety is critical

### Result Mapping Best Practices

1. **Entity Mapping**: Use `SELECT *` and return entity type
2. **DTO Mapping**: Use column aliases matching DTO constructor parameters
3. **Interface Projection**: Use aliases matching interface getter methods
4. **Object[]**: For complex or dynamic result structures
5. **Map**: For completely dynamic results

### Performance Considerations

- Use projections (DTO/Interface) when you don't need full entity
- Limit result sets with WHERE, LIMIT, and pagination
- Use indexes on frequently queried columns
- Avoid N+1 problems with proper JOINs
- Consider caching for frequently accessed data

## Common Pitfalls and Solutions

### 1. Constructor Matching

**Problem**: DTO constructor parameters don't match query columns

**Solution**: Ensure column aliases match constructor parameter names exactly:
```java
// Query
SELECT e.id as id, e.first_name as firstName ...

// DTO Constructor
public EmployeeSummaryDTO(Long id, String firstName, ...)
```

### 2. Type Conversion

**Problem**: Database types don't match Java types

**Solution**: Use appropriate Java types that match SQL types:
- SQL `DECIMAL` → Java `BigDecimal`
- SQL `DATE` → Java `LocalDate`
- SQL `TIMESTAMP` → Java `LocalDateTime`

### 3. Null Handling

**Problem**: Native queries can return null values

**Solution**: Use Optional or null checks:
```java
Optional<Employee> findByEmailNative(String email);
```

### 4. Reserved Keywords

**Problem**: SQL keywords as column/table names

**Solution**: Use backticks or quotes:
```sql
SELECT `order`, `date` FROM `table`
```

## Advanced Patterns

### Named Native Queries

Defined in Entity class:
```java
@NamedNativeQuery(
    name = "Employee.findByDepartmentNative",
    query = "SELECT * FROM employees WHERE department = :department",
    resultClass = Employee.class
)
```

### Result Set Mapping

For complex result structures:
```java
@SqlResultSetMapping(
    name = "EmployeeWithDepartment",
    entities = {
        @EntityResult(entityClass = Employee.class),
        @EntityResult(entityClass = Department.class)
    }
)
```

## Resources

- [Spring Data JPA Documentation](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/)
- [JPA Specification](https://jakarta.ee/specifications/persistence/)
- [H2 Database Documentation](https://www.h2database.com/html/main.html)

## License

This project is for educational purposes.
