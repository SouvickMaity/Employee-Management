package com.example.employee.service;

import com.example.employee.dto.LoginRequest;
import com.example.employee.entity.*;
import com.example.employee.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.*;
import java.util.Map;

@Service
public class AuthService {

    private static final Duration TOKEN_VALIDITY = Duration.ofHours(8);

    private final EmployeeRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    public AuthService(EmployeeRepository repository,
                       PasswordEncoder passwordEncoder,
                       JwtEncoder jwtEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
    }

    public Map<String, String> login(LoginRequest request) {
        Employee employee = authenticate(request);
        String token = createToken(employee);

        return Map.of(
                "token", token,
                "role", employee.getRole().name()
        );
    }

    private Employee authenticate(LoginRequest request) {
        return repository.findByEmailIgnoreCase(request.email().trim())
                .filter(this::isActive)
                .filter(employee -> passwordMatches(request.password(), employee))
                .orElseThrow(this::invalidCredentials);
    }

    private boolean isActive(Employee employee) {
        return employee.getStatus() == EmployeeStatus.ACTIVE;
    }

    private boolean passwordMatches(String rawPassword, Employee employee) {
        return employee.getPasswordHash() != null
                && passwordEncoder.matches(rawPassword, employee.getPasswordHash());
    }

    private ResponseStatusException invalidCredentials() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
    }

    private String createToken(Employee employee) {
        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(employee.getId().toString())
                .issuedAt(now)
                .expiresAt(now.plus(TOKEN_VALIDITY))
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims))
                .getTokenValue();
    }
}