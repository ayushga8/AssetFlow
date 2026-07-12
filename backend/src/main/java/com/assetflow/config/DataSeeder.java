package com.assetflow.config;

import com.assetflow.entity.AssetCategory;
import com.assetflow.entity.Department;
import com.assetflow.entity.Employee;
import com.assetflow.enums.EmployeeRole;
import com.assetflow.repository.AssetCategoryRepository;
import com.assetflow.repository.DepartmentRepository;
import com.assetflow.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {
    private final EmployeeRepository employeeRepo;
    private final AssetCategoryRepository categoryRepo;
    private final DepartmentRepository departmentRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Seed admin
        if (!employeeRepo.existsByEmail("admin@assetflow.com")) {
            employeeRepo.save(Employee.builder()
                    .firstName("System").lastName("Admin")
                    .email("admin@assetflow.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(EmployeeRole.ADMIN).active(true)
                    .build());
            System.out.println("✅ Seeded admin user: admin@assetflow.com / admin123");
        }

        // Seed categories
        if (categoryRepo.count() == 0) {
            var cats = List.of(
                cat("Laptops & Desktops", "Computers, workstations, and portable devices"),
                cat("Monitors & Displays", "External monitors, projectors, and screens"),
                cat("Peripherals", "Keyboards, mice, webcams, headsets"),
                cat("Mobile Devices", "Phones, tablets, and mobile hotspots"),
                cat("Networking Equipment", "Routers, switches, access points, cables"),
                cat("Furniture", "Desks, chairs, standing desks, cabinets"),
                cat("Vehicles", "Company cars, vans, and fleet vehicles"),
                cat("Software Licenses", "Licensed software seats and subscriptions"),
                cat("Lab Equipment", "Testing tools, measurement devices, prototyping gear"),
                cat("Office Supplies", "Printers, scanners, whiteboards, stationery")
            );
            categoryRepo.saveAll(cats);
            System.out.println("✅ Seeded " + cats.size() + " asset categories");
        }

        // Seed departments
        if (departmentRepo.count() == 0) {
            var depts = List.of(
                dept("Engineering", "Software development and technical operations"),
                dept("Human Resources", "People operations, hiring, and employee welfare"),
                dept("Finance", "Accounting, budgets, and financial planning"),
                dept("Marketing", "Brand, campaigns, and communications"),
                dept("Operations", "Facilities, logistics, and day-to-day operations"),
                dept("IT Support", "Internal tech support and infrastructure")
            );
            departmentRepo.saveAll(depts);
            System.out.println("✅ Seeded " + depts.size() + " departments");
        }
    }

    private AssetCategory cat(String name, String desc) {
        return AssetCategory.builder().name(name).description(desc).build();
    }

    private Department dept(String name, String desc) {
        return Department.builder().name(name).description(desc).active(true).build();
    }
}
