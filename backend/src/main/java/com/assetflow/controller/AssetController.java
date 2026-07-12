package com.assetflow.controller;

import com.assetflow.entity.*;
import com.assetflow.enums.*;
import com.assetflow.service.AssetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AssetController {
    private final AssetService assetService;

    // ── Assets ──

    @PostMapping("/assets")
    @PreAuthorize("hasAnyRole('ADMIN','ASSET_MANAGER')")
    public ResponseEntity<?> create(@RequestBody Map<String, Object> body, @AuthenticationPrincipal Employee me) {
        var asset = assetService.create(
                (String) body.get("name"), (String) body.get("description"),
                Long.valueOf(body.get("categoryId").toString()),
                (String) body.get("serialNumber"),
                body.get("acquisitionDate") != null ? LocalDate.parse(body.get("acquisitionDate").toString()) : null,
                body.get("acquisitionCost") != null ? new BigDecimal(body.get("acquisitionCost").toString()) : null,
                (String) body.get("location"),
                (String) body.get("condition"),
                Boolean.TRUE.equals(body.get("bookable")),
                me);
        return ResponseEntity.ok(asset);
    }

    @GetMapping("/assets")
    public ResponseEntity<List<Asset>> list() { return ResponseEntity.ok(assetService.findAll()); }

    @GetMapping("/assets/{id}")
    public ResponseEntity<Asset> get(@PathVariable Long id) { return ResponseEntity.ok(assetService.findById(id)); }

    @PutMapping("/assets/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','ASSET_MANAGER')")
    public ResponseEntity<?> changeStatus(@PathVariable Long id, @RequestBody Map<String, String> body,
                                          @AuthenticationPrincipal Employee me) {
        return ResponseEntity.ok(assetService.changeStatus(id, AssetStatus.valueOf(body.get("status")), me));
    }

    // ── Allocations ──

    @PostMapping("/allocations")
    @PreAuthorize("hasAnyRole('ADMIN','ASSET_MANAGER','DEPARTMENT_HEAD')")
    public ResponseEntity<?> allocate(@RequestBody Map<String, Object> body, @AuthenticationPrincipal Employee me) {
        return ResponseEntity.ok(assetService.allocate(
                Long.valueOf(body.get("assetId").toString()),
                Long.valueOf(body.get("employeeId").toString()),
                body.get("expectedReturnDate") != null ? LocalDate.parse(body.get("expectedReturnDate").toString()) : null,
                (String) body.get("notes"), me));
    }

    @PostMapping("/allocations/{id}/return")
    public ResponseEntity<?> returnAsset(@PathVariable Long id, @AuthenticationPrincipal Employee me) {
        return ResponseEntity.ok(assetService.returnAsset(id, me));
    }

    @GetMapping("/allocations")
    public ResponseEntity<?> listAllocations(@RequestParam(required = false) String status) {
        if (status != null) return ResponseEntity.ok(assetService.getAllocationRepo().findByStatus(AllocationStatus.valueOf(status)));
        return ResponseEntity.ok(assetService.getAllocationRepo().findAll());
    }

    // ── Transfers ──

    @PostMapping("/transfer-requests")
    public ResponseEntity<?> requestTransfer(@RequestBody Map<String, Object> body, @AuthenticationPrincipal Employee me) {
        return ResponseEntity.ok(assetService.requestTransfer(
                Long.valueOf(body.get("assetId").toString()),
                Long.valueOf(body.get("toEmployeeId").toString()),
                (String) body.get("reason"), me));
    }

    @GetMapping("/transfer-requests")
    public ResponseEntity<?> listTransfers(@RequestParam(required = false) String status) {
        if (status != null) return ResponseEntity.ok(assetService.getTransferRepo().findByStatus(TransferStatus.valueOf(status)));
        return ResponseEntity.ok(assetService.getTransferRepo().findAll());
    }

    @PutMapping("/transfer-requests/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN','ASSET_MANAGER')")
    public ResponseEntity<?> approveTransfer(@PathVariable Long id, @AuthenticationPrincipal Employee me) {
        return ResponseEntity.ok(assetService.approveTransfer(id, me));
    }

    @PutMapping("/transfer-requests/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN','ASSET_MANAGER')")
    public ResponseEntity<?> rejectTransfer(@PathVariable Long id, @RequestBody Map<String, String> body,
                                            @AuthenticationPrincipal Employee me) {
        return ResponseEntity.ok(assetService.rejectTransfer(id, body.get("reason"), me));
    }

    // ── Maintenance ──

    @PostMapping("/maintenance-requests")
    public ResponseEntity<?> createMaintenance(@RequestBody Map<String, Object> body, @AuthenticationPrincipal Employee me) {
        return ResponseEntity.ok(assetService.createMaintenance(
                Long.valueOf(body.get("assetId").toString()), (String) body.get("description"), me));
    }

    @GetMapping("/maintenance-requests")
    public ResponseEntity<?> listMaintenance(@RequestParam(required = false) String status) {
        if (status != null) return ResponseEntity.ok(assetService.getMaintenanceRepo().findByStatus(MaintenanceStatus.valueOf(status)));
        return ResponseEntity.ok(assetService.getMaintenanceRepo().findAll());
    }

    @PutMapping("/maintenance-requests/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','ASSET_MANAGER')")
    public ResponseEntity<?> updateMaintenance(@PathVariable Long id, @RequestBody Map<String, Object> body,
                                                @AuthenticationPrincipal Employee me) {
        return ResponseEntity.ok(assetService.updateMaintenanceStatus(id,
                MaintenanceStatus.valueOf(body.get("status").toString()),
                body.get("technicianId") != null ? Long.valueOf(body.get("technicianId").toString()) : null,
                (String) body.get("notes"), (String) body.get("condition"), me));
    }

    // ── Bookings ──

    @PostMapping("/bookings")
    public ResponseEntity<?> book(@RequestBody Map<String, Object> body, @AuthenticationPrincipal Employee me) {
        return ResponseEntity.ok(assetService.createBooking(
                Long.valueOf(body.get("assetId").toString()),
                LocalDate.parse(body.get("bookingDate").toString()),
                LocalTime.parse(body.get("startTime").toString()),
                LocalTime.parse(body.get("endTime").toString()),
                (String) body.get("purpose"), me));
    }

    @GetMapping("/bookings")
    public ResponseEntity<?> listBookings(@RequestParam(required = false) Long assetId) {
        if (assetId != null) return ResponseEntity.ok(assetService.getBookingRepo().findByAssetIdAndBookingDate(assetId, LocalDate.now()));
        return ResponseEntity.ok(assetService.getBookingRepo().findAll());
    }
}
