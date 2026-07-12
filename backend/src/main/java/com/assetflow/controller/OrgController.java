package com.assetflow.controller;

import com.assetflow.entity.*;
import com.assetflow.enums.EmployeeRole;
import com.assetflow.exception.ApiException;
import com.assetflow.repository.*;
import com.assetflow.service.ActivityLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OrgController {
    private final DepartmentRepository deptRepo;
    private final AssetCategoryRepository catRepo;
    private final EmployeeRepository empRepo;
    private final ActivityLogService logService;

    // ── Departments ──

    @PostMapping("/departments")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createDept(@RequestBody Map<String, Object> body, @AuthenticationPrincipal Employee me) {
        var dept = Department.builder()
                .name((String) body.get("name"))
                .description((String) body.get("description"))
                .active(true).build();
        if (body.get("parentId") != null)
            dept.setParent(deptRepo.findById(Long.valueOf(body.get("parentId").toString())).orElse(null));
        deptRepo.save(dept);
        logService.log(me, "DEPT_CREATED", "Department", dept.getId(), dept.getName());
        return ResponseEntity.ok(dept);
    }

    @GetMapping("/departments")
    @PreAuthorize("hasAnyRole('ADMIN','ASSET_MANAGER','DEPARTMENT_HEAD')")
    public ResponseEntity<?> listDepts() { return ResponseEntity.ok(deptRepo.findAll()); }

    @GetMapping("/departments/{id}")
    public ResponseEntity<?> getDept(@PathVariable Long id) {
        return ResponseEntity.ok(deptRepo.findById(id).orElseThrow(() -> ApiException.notFound("Department")));
    }

    @PutMapping("/departments/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateDept(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        var dept = deptRepo.findById(id).orElseThrow(() -> ApiException.notFound("Department"));
        if (body.containsKey("name")) dept.setName((String) body.get("name"));
        if (body.containsKey("description")) dept.setDescription((String) body.get("description"));
        if (body.containsKey("active")) dept.setActive(Boolean.TRUE.equals(body.get("active")));
        if (body.get("headId") != null)
            dept.setHead(empRepo.findById(Long.valueOf(body.get("headId").toString())).orElse(null));
        deptRepo.save(dept);
        return ResponseEntity.ok(dept);
    }

    // ── Asset Categories ──

    @PostMapping("/asset-categories")
    @PreAuthorize("hasAnyRole('ADMIN','ASSET_MANAGER')")
    public ResponseEntity<?> createCat(@RequestBody Map<String, String> body) {
        var cat = AssetCategory.builder()
                .name(body.get("name")).description(body.get("description"))
                .customFields(body.get("customFields")).build();
        catRepo.save(cat);
        return ResponseEntity.ok(cat);
    }

    @GetMapping("/asset-categories")
    public ResponseEntity<?> listCats() { return ResponseEntity.ok(catRepo.findAll()); }

    @PutMapping("/asset-categories/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','ASSET_MANAGER')")
    public ResponseEntity<?> updateCat(@PathVariable Long id, @RequestBody Map<String, String> body) {
        var cat = catRepo.findById(id).orElseThrow(() -> ApiException.notFound("Category"));
        if (body.containsKey("name")) cat.setName(body.get("name"));
        if (body.containsKey("description")) cat.setDescription(body.get("description"));
        catRepo.save(cat);
        return ResponseEntity.ok(cat);
    }

    // ── Employees ──

    @GetMapping("/employees")
    @PreAuthorize("hasAnyRole('ADMIN','ASSET_MANAGER','DEPARTMENT_HEAD')")
    public ResponseEntity<?> listEmployees() { return ResponseEntity.ok(empRepo.findAll()); }

    @GetMapping("/employees/{id}")
    public ResponseEntity<?> getEmployee(@PathVariable Long id) {
        return ResponseEntity.ok(empRepo.findById(id).orElseThrow(() -> ApiException.notFound("Employee")));
    }

    @PutMapping("/employees/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> changeRole(@PathVariable Long id, @RequestBody Map<String, String> body,
                                        @AuthenticationPrincipal Employee me) {
        var emp = empRepo.findById(id).orElseThrow(() -> ApiException.notFound("Employee"));
        emp.setRole(EmployeeRole.valueOf(body.get("role")));
        empRepo.save(emp);
        logService.log(me, "ROLE_CHANGED", "Employee", id, emp.getFullName() + " → " + emp.getRole());
        return ResponseEntity.ok(emp);
    }

    @PutMapping("/employees/{id}/department")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> assignDept(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        var emp = empRepo.findById(id).orElseThrow(() -> ApiException.notFound("Employee"));
        if (body.get("departmentId") != null)
            emp.setDepartment(deptRepo.findById(Long.valueOf(body.get("departmentId").toString())).orElse(null));
        empRepo.save(emp);
        return ResponseEntity.ok(emp);
    }

    @PutMapping("/employees/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> toggleStatus(@PathVariable Long id) {
        var emp = empRepo.findById(id).orElseThrow(() -> ApiException.notFound("Employee"));
        emp.setActive(!emp.isActive());
        empRepo.save(emp);
        return ResponseEntity.ok(emp);
    }
}
