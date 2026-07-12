package com.assetflow.repository;

import com.assetflow.entity.Allocation;
import com.assetflow.enums.AllocationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AllocationRepository extends JpaRepository<Allocation, Long> {
    Optional<Allocation> findByAssetIdAndStatus(Long assetId, AllocationStatus status);
    List<Allocation> findByStatusAndExpectedReturnDateBefore(AllocationStatus status, LocalDate date);
    List<Allocation> findByEmployeeId(Long employeeId);
    List<Allocation> findByStatus(AllocationStatus status);
    long countByStatus(AllocationStatus status);
}
