package com.example.employee.config;

import com.example.employee.entity.*;
import com.example.employee.entity.Role;
import com.example.employee.repository.EmployeeRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminSeeder {

    @Bean
    CommandLineRunner seedAdmin(EmployeeRepository repository, PasswordEncoder encoder,
            @Value("${app.admin-email}") String email, @Value("${app.admin-password}") String password) {
        return args -> {
            if (repository.existsByRole(Role.ADMIN)) return;
            if (password.length() < 8) throw new IllegalStateException("Set ADMIN_PASSWORD (8+ characters)");
            Employee admin = repository.findByEmailIgnoreCase(email).orElseGet(() -> {
                Employee e = new Employee();
                e.setName("Administrator");
                e.setEmail(email.toLowerCase());
                e.setMobileNumber("9999999999");
                e.setDepartment("Administration");
                e.setDesignation("Admin");
                e.setSalary(BigDecimal.ONE);
                e.setJoiningDate(LocalDate.now());
                return e;
            });
            admin.setStatus(EmployeeStatus.ACTIVE);
            admin.setRole(Role.ADMIN);
            admin.setPasswordHash(encoder.encode(password));
            repository.save(admin);
        };
    }
}


