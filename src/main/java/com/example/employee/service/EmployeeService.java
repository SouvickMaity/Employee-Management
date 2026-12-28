package com.example.employee.service;

import com.example.employee.dto.*;
import com.example.employee.entity.*;
import com.example.employee.exception.*;
import com.example.employee.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class EmployeeService {
    private final EmployeeRepository repository;
    private final PasswordEncoder encoder;

    public EmployeeService(EmployeeRepository repository, PasswordEncoder encoder){
        this.repository=repository;
        this.encoder=encoder;
    }



    public EmployeeResponse create(EmployeeRequest r) {
        String email = r.email().toLowerCase(Locale.ROOT);
        if (repository.existsByEmailIgnoreCase(email)) throw new DuplicateEmailException(email);
        if (r.password() == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is required");
        Employee e = new Employee();
        apply(e, r, email);
        return EmployeeResponse.from(repository.save(e));
    }

    public EmployeeResponse update(Long id, EmployeeRequest r, Long currentId) {
        Employee e = find(id);
        if (id.equals(currentId) && ((r.role() != null && r.role() != Role.ADMIN) || r.status() != EmployeeStatus.ACTIVE))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You cannot demote or deactivate yourself");
        String email = r.email().toLowerCase(Locale.ROOT);
        if (repository.existsByEmailIgnoreCaseAndIdNot(email, id)) throw new DuplicateEmailException(email);
        apply(e, r, email);
        return EmployeeResponse.from(repository.save(e));
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getById(Long id) {
        return EmployeeResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public Page<EmployeeResponse> getAll(EmployeeStatus status, Pageable pageable) {
        Page<Employee> page = status == null ? repository.findAll(pageable) : repository.findByStatus(status, pageable);
        return page.map(EmployeeResponse::from);
    }

    public EmployeeResponse updateProfile(Long id, ProfileRequest r) {
        Employee e = find(id);
        e.setName(r.name().trim());
        e.setMobileNumber(r.mobileNumber());
        if (r.password() != null) e.setPasswordHash(encoder.encode(r.password()));
        return EmployeeResponse.from(e);
    }

    @Transactional(readOnly = true)
    public List<ColleagueResponse> colleagues(Long id, String name) {
        return repository.findByDepartmentIgnoreCaseAndNameContainingIgnoreCaseOrderByName(find(id).getDepartment(), name)
                .stream().map(ColleagueResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> searchByName(String name) {
        return map(repository.findByNameContainingIgnoreCase(name));
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> getByDepartment(String department) {
        return map(repository.findByDepartmentIgnoreCase(department));
    }

    public void delete(Long id, Long currentId) {
        if (id.equals(currentId)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You cannot delete yourself");
        repository.delete(find(id));
    }

    private Employee find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with ID " + id));
    }

    private List<EmployeeResponse> map(List<Employee> list) {
        return list.stream().map(EmployeeResponse::from).toList();
    }

    private void apply(Employee e, EmployeeRequest r, String email) {
        e.setName(r.name().trim());
        e.setEmail(email);
        e.setMobileNumber(r.mobileNumber());
        e.setDepartment(r.department().trim());
        e.setDesignation(r.designation().trim());
        e.setSalary(r.salary());
        e.setJoiningDate(r.joiningDate());
        e.setStatus(r.status());
        if (r.role() != null) e.setRole(r.role());
        if (r.password() != null) e.setPasswordHash(encoder.encode(r.password()));
    }
}
