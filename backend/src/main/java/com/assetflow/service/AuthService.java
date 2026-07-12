package com.assetflow.service;

import com.assetflow.entity.Employee;
import com.assetflow.enums.EmployeeRole;
import com.assetflow.exception.ApiException;
import com.assetflow.repository.EmployeeRepository;
import com.assetflow.security.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final EmployeeRepository employeeRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    @Transactional
    public Map<String, Object> signup(String firstName, String lastName, String email, String password) {
        if (employeeRepo.existsByEmail(email)) throw ApiException.conflict("Email already registered");

        var emp = Employee.builder()
                .firstName(firstName).lastName(lastName)
                .email(email).password(passwordEncoder.encode(password))
                .role(EmployeeRole.EMPLOYEE).active(true)
                .build();
        employeeRepo.save(emp);

        String token = jwtProvider.generateToken(emp.getId(), emp.getEmail(), emp.getRole().name());
        return Map.of("token", token, "employee", toMap(emp));
    }

    public Map<String, Object> login(String email, String password) {
        var emp = employeeRepo.findByEmail(email)
                .orElseThrow(() -> ApiException.badRequest("Invalid email or password"));
        if (!passwordEncoder.matches(password, emp.getPassword()))
            throw ApiException.badRequest("Invalid email or password");
        if (!emp.isActive()) throw ApiException.forbidden("Account is deactivated");

        String token = jwtProvider.generateToken(emp.getId(), emp.getEmail(), emp.getRole().name());
        return Map.of("token", token, "employee", toMap(emp));
    }

    public Map<String, Object> toMap(Employee e) {
        return Map.of(
                "id", e.getId(), "firstName", e.getFirstName(), "lastName", e.getLastName(),
                "email", e.getEmail(), "role", e.getRole().name(), "active", e.isActive(),
                "departmentId", e.getDepartment() != null ? e.getDepartment().getId() : 0
        );
    }
}
