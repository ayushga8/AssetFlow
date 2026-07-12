package com.assetflow.controller;

import com.assetflow.enums.*;
import com.assetflow.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {
    private final AssetRepository assetRepo;
    private final AllocationRepository allocationRepo;
    private final MaintenanceRequestRepository maintenanceRepo;
    private final ActivityLogRepository logRepo;

    @GetMapping("/stats")
    public ResponseEntity<?> stats() {
        long total = assetRepo.count();
        long allocated = assetRepo.countByStatus(AssetStatus.ALLOCATED);
        long available = assetRepo.countByStatus(AssetStatus.AVAILABLE);
        long maintenance = assetRepo.countByStatus(AssetStatus.UNDER_MAINTENANCE);
        long overdue = allocationRepo.countByStatus(AllocationStatus.OVERDUE);
        long pendingMaint = maintenanceRepo.countByStatus(MaintenanceStatus.PENDING);

        return ResponseEntity.ok(Map.of(
                "totalAssets", total, "allocated", allocated, "available", available,
                "underMaintenance", maintenance, "overdueAllocations", overdue,
                "pendingMaintenance", pendingMaint,
                "utilizationPercent", total > 0 ? (allocated * 100) / total : 0
        ));
    }

    @GetMapping("/overdue")
    public ResponseEntity<?> overdue() {
        return ResponseEntity.ok(allocationRepo.findByStatus(AllocationStatus.OVERDUE));
    }

    @GetMapping("/upcoming-returns")
    public ResponseEntity<?> upcomingReturns() {
        return ResponseEntity.ok(allocationRepo.findByStatusAndExpectedReturnDateBefore(
                AllocationStatus.ACTIVE, LocalDate.now().plusDays(7)));
    }

    @GetMapping("/recent-activity")
    public ResponseEntity<?> recentActivity() {
        return ResponseEntity.ok(logRepo.findTop20ByOrderByCreatedAtDesc());
    }
}
