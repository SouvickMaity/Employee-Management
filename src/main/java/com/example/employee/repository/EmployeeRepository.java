package com.example.employee.repository;

import com.example.employee.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
    List<Employee> findByNameContainingIgnoreCase(String name);
    List<Employee> findByDepartmentIgnoreCase(String department);
    Page<Employee> findByStatus(EmployeeStatus status, Pageable pageable);
    Optional<Employee> findByEmailIgnoreCase(String email);
    boolean existsByRole(Role role);
    List<Employee> findByDepartmentIgnoreCaseAndNameContainingIgnoreCaseOrderByName(String department, String name);
}
