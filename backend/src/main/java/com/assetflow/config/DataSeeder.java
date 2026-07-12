package com.assetflow.config;

import com.assetflow.entity.Employee;
import com.assetflow.enums.EmployeeRole;
import com.assetflow.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final EmployeeRepository employeeRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!employeeRepo.existsByEmail("admin@assetflow.com")) {
            employeeRepo.save(Employee.builder()
                    .firstName("System").lastName("Admin")
                    .email("admin@assetflow.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(EmployeeRole.ADMIN).active(true)
                    .build());
            System.out.println("✅ Seeded admin user: admin@assetflow.com / admin123");
        }
    }
}
