package com.assetflow.repository;

import com.assetflow.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
    List<Department> findByParentIsNull();
    boolean existsByName(String name);
}
