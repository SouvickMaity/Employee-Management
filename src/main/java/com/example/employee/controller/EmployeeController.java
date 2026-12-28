package com.example.employee.controller;

import com.example.employee.dto.*;
import com.example.employee.entity.EmployeeStatus;
import com.example.employee.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.security.core.Authentication;
import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {
    private final EmployeeService service;

    public EmployeeController(EmployeeService service){
        this.service=service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse create(@Valid @RequestBody EmployeeRequest request) {
        return service.create(request);
    }

    @GetMapping
    public PagedModel<EmployeeResponse> getAll(
            @RequestParam(name = "status", required = false) EmployeeStatus status, Pageable pageable) {
        return new PagedModel<>(service.getAll(status, pageable));
    }

    @GetMapping("/me")
    public EmployeeResponse me(Authentication auth) {
        return service.getById(Long.valueOf(auth.getName()));
    }

    @PutMapping("/me")
    public EmployeeResponse updateMe(@Valid @RequestBody ProfileRequest request, Authentication auth) {
        return service.updateProfile(Long.valueOf(auth.getName()), request);
    }

    @GetMapping("/colleagues")
    public List<ColleagueResponse> colleagues(
            @RequestParam(name = "name", defaultValue = "") String name, Authentication auth) {
        return service.colleagues(Long.valueOf(auth.getName()), name);
    }

    @GetMapping("/{id}")
    public EmployeeResponse getById(@PathVariable("id") Long id) {
        return service.getById(id);
    }

    @GetMapping("/search")
    public List<EmployeeResponse> search(@RequestParam("name") String name) {
        return service.searchByName(name);
    }

    @GetMapping("/department/{department}")
    public List<EmployeeResponse> byDepartment(@PathVariable("department") String department) {
        return service.getByDepartment(department);
    }

    @PutMapping("/{id}")
    public EmployeeResponse update(@PathVariable("id") Long id, @Valid @RequestBody EmployeeRequest request,
            Authentication auth) {
        return service.update(id, request, Long.valueOf(auth.getName()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id, Authentication auth) {
        service.delete(id, Long.valueOf(auth.getName()));
    }
}
