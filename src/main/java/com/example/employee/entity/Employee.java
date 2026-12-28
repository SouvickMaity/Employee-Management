package com.example.employee.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "employees")
@Getter
@Setter
@NoArgsConstructor
@SQLDelete(sql = "UPDATE employees SET deleted = true WHERE id = ?")
@SQLRestriction("deleted = false")
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String email;
    private String mobileNumber;
    private String department;
    private String designation;
    private BigDecimal salary;
    private LocalDate joiningDate;
    @Enumerated(EnumType.STRING)
    private EmployeeStatus status;
    private String passwordHash;
    @Enumerated(EnumType.STRING)
    private Role role = Role.USER;
}
