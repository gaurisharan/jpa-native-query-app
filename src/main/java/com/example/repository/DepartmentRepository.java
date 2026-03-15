package com.example.repository;

import com.example.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {
    
    @Query(value = "SELECT * FROM departments WHERE name = :name", 
           nativeQuery = true)
    Optional<Department> findByNameNative(@Param("name") String name);
    
    @Query(value = "SELECT * FROM departments WHERE budget > :minBudget ORDER BY budget DESC", 
           nativeQuery = true)
    List<Department> findDepartmentsAboveBudget(@Param("minBudget") Double minBudget);
    
    @Query(value = """
        SELECT d.* FROM departments d
        INNER JOIN employees e ON d.name = e.department
        GROUP BY d.id, d.name, d.location, d.budget
        HAVING COUNT(e.id) > :minEmployees
        """, 
        nativeQuery = true)
    List<Department> findDepartmentsWithMinimumEmployees(@Param("minEmployees") Long minEmployees);
}
