package com.ems.api.repository;

import com.ems.api.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {

    @Query("""
            SELECT e FROM Employee e JOIN FETCH e.department d
            WHERE LOWER(e.name) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(e.email) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(d.name) LIKE LOWER(CONCAT('%', :q, '%'))
            """)
    Page<Employee> search(@Param("q") String query, Pageable pageable);
}
