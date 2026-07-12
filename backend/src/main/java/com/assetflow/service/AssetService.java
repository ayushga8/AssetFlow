package com.assetflow.service;

import com.assetflow.entity.*;
import com.assetflow.enums.*;
import com.assetflow.exception.ApiException;
import com.assetflow.repository.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Getter
public class AssetService {
    private final AssetRepository assetRepo;
    private final AssetCategoryRepository categoryRepo;
    private final AllocationRepository allocationRepo;
    private final TransferRequestRepository transferRepo;
    private final BookingRepository bookingRepo;
    private final MaintenanceRequestRepository maintenanceRepo;
    private final EmployeeRepository employeeRepo;
    private final ActivityLogService logService;
    private final NotificationService notifService;

    // ── Asset CRUD ──

    @Transactional
    public Asset create(String name, String description, Long categoryId, String serialNumber,
                        LocalDate acquisitionDate, BigDecimal acquisitionCost, String location,
                        String condition, boolean bookable, Employee by) {
        var cat = categoryRepo.findById(categoryId).orElseThrow(() -> ApiException.notFound("Category"));
        var asset = Asset.builder()
                .assetTag(generateTag()).name(name).description(description)
                .category(cat).serialNumber(serialNumber)
                .acquisitionDate(acquisitionDate).acquisitionCost(acquisitionCost)
                .location(location).condition(condition != null ? AssetCondition.valueOf(condition) : AssetCondition.NEW)
                .bookable(bookable).status(AssetStatus.AVAILABLE)
                .build();
        assetRepo.save(asset);
        logService.log(by, "ASSET_CREATED", "Asset", asset.getId(), "Created " + asset.getAssetTag());
        return asset;
    }

    private String generateTag() {
        return String.format("AF-%04d", assetRepo.findMaxId() + 1);
    }

    public List<Asset> findAll() { return assetRepo.findAll(); }
    public Asset findById(Long id) { return assetRepo.findById(id).orElseThrow(() -> ApiException.notFound("Asset")); }

    // ── Allocation (the tricky one) ──

    private static final Map<AssetStatus, Set<AssetStatus>> VALID_TRANSITIONS = Map.of(
            AssetStatus.AVAILABLE, Set.of(AssetStatus.ALLOCATED, AssetStatus.RESERVED, AssetStatus.UNDER_MAINTENANCE, AssetStatus.RETIRED, AssetStatus.DISPOSED, AssetStatus.LOST),
            AssetStatus.ALLOCATED, Set.of(AssetStatus.AVAILABLE, AssetStatus.UNDER_MAINTENANCE, AssetStatus.LOST),
            AssetStatus.RESERVED, Set.of(AssetStatus.ALLOCATED, AssetStatus.AVAILABLE),
            AssetStatus.UNDER_MAINTENANCE, Set.of(AssetStatus.AVAILABLE, AssetStatus.RETIRED, AssetStatus.DISPOSED),
            AssetStatus.LOST, Set.of(AssetStatus.AVAILABLE),
            AssetStatus.RETIRED, Set.of(AssetStatus.DISPOSED),
            AssetStatus.DISPOSED, Set.of()
    );

    private void validateTransition(AssetStatus from, AssetStatus to) {
        if (!VALID_TRANSITIONS.getOrDefault(from, Set.of()).contains(to))
            throw ApiException.badRequest("Cannot transition asset from " + from + " to " + to);
    }

    @Transactional
    public Allocation allocate(Long assetId, Long employeeId, LocalDate expectedReturn, String notes, Employee by) {
        var asset = findById(assetId);

        // RULE: cannot allocate if already allocated — offer transfer instead
        if (asset.getStatus() == AssetStatus.ALLOCATED) {
            throw ApiException.conflict("Asset " + asset.getAssetTag() + " is already allocated to " +
                    (asset.getCurrentAssignee() != null ? asset.getCurrentAssignee().getFullName() : "someone") +
                    ". Submit a Transfer Request instead.");
        }
        validateTransition(asset.getStatus(), AssetStatus.ALLOCATED);

        var emp = findEmployee(employeeId);
        var alloc = Allocation.builder()
                .asset(asset).employee(emp).allocatedBy(by)
                .allocationDate(LocalDate.now()).expectedReturnDate(expectedReturn)
                .status(AllocationStatus.ACTIVE).notes(notes).build();

        asset.setStatus(AssetStatus.ALLOCATED);
        asset.setCurrentAssignee(emp);
        assetRepo.save(asset);
        allocationRepo.save(alloc);

        logService.log(by, "ASSET_ALLOCATED", "Asset", assetId, asset.getAssetTag() + " → " + emp.getFullName());
        notifService.send(emp, "Asset Allocated", "You've been allocated " + asset.getAssetTag(), "ALLOCATION", alloc.getId());
        return alloc;
    }

    @Transactional
    public Allocation returnAsset(Long allocationId, Employee by) {
        var alloc = allocationRepo.findById(allocationId).orElseThrow(() -> ApiException.notFound("Allocation"));
        if (alloc.getStatus() != AllocationStatus.ACTIVE && alloc.getStatus() != AllocationStatus.OVERDUE)
            throw ApiException.badRequest("Allocation is not active");

        alloc.setStatus(AllocationStatus.RETURNED);
        alloc.setActualReturnDate(LocalDate.now());
        allocationRepo.save(alloc);

        var asset = alloc.getAsset();
        asset.setStatus(AssetStatus.AVAILABLE);
        asset.setCurrentAssignee(null);
        assetRepo.save(asset);

        logService.log(by, "ASSET_RETURNED", "Asset", asset.getId(), asset.getAssetTag() + " returned");
        return alloc;
    }

    // ── Transfer ──

    @Transactional
    public TransferRequest requestTransfer(Long assetId, Long toEmployeeId, String reason, Employee by) {
        var asset = findById(assetId);
        if (asset.getStatus() != AssetStatus.ALLOCATED)
            throw ApiException.badRequest("Asset is not currently allocated");

        var tr = TransferRequest.builder()
                .asset(asset).fromEmployee(asset.getCurrentAssignee())
                .toEmployee(findEmployee(toEmployeeId)).requestedBy(by)
                .reason(reason).status(TransferStatus.PENDING).build();
        transferRepo.save(tr);
        logService.log(by, "TRANSFER_REQUESTED", "TransferRequest", tr.getId(), asset.getAssetTag() + " transfer requested");
        return tr;
    }

    @Transactional
    public TransferRequest approveTransfer(Long transferId, Employee by) {
        var tr = transferRepo.findById(transferId).orElseThrow(() -> ApiException.notFound("TransferRequest"));
        if (tr.getStatus() != TransferStatus.PENDING) throw ApiException.badRequest("Transfer is not pending");

        // Close old allocation
        var oldAlloc = allocationRepo.findByAssetIdAndStatus(tr.getAsset().getId(), AllocationStatus.ACTIVE);
        oldAlloc.ifPresent(a -> { a.setStatus(AllocationStatus.TRANSFERRED); a.setActualReturnDate(LocalDate.now()); allocationRepo.save(a); });

        // Create new allocation
        var newAlloc = Allocation.builder()
                .asset(tr.getAsset()).employee(tr.getToEmployee()).allocatedBy(by)
                .allocationDate(LocalDate.now()).status(AllocationStatus.ACTIVE).build();
        allocationRepo.save(newAlloc);

        // Update asset assignee
        tr.getAsset().setCurrentAssignee(tr.getToEmployee());
        assetRepo.save(tr.getAsset());

        tr.setStatus(TransferStatus.APPROVED);
        tr.setApprovedBy(by);
        transferRepo.save(tr);

        notifService.send(tr.getToEmployee(), "Asset Transferred", "You received " + tr.getAsset().getAssetTag(), "TRANSFER", tr.getId());
        return tr;
    }

    @Transactional
    public TransferRequest rejectTransfer(Long transferId, String reason, Employee by) {
        var tr = transferRepo.findById(transferId).orElseThrow(() -> ApiException.notFound("TransferRequest"));
        if (tr.getStatus() != TransferStatus.PENDING) throw ApiException.badRequest("Transfer is not pending");
        tr.setStatus(TransferStatus.REJECTED);
        tr.setRejectionReason(reason);
        tr.setApprovedBy(by);
        transferRepo.save(tr);
        return tr;
    }

    // ── Maintenance ──

    private static final Map<MaintenanceStatus, Set<MaintenanceStatus>> MAINT_TRANSITIONS = Map.of(
            MaintenanceStatus.PENDING, Set.of(MaintenanceStatus.APPROVED, MaintenanceStatus.REJECTED),
            MaintenanceStatus.APPROVED, Set.of(MaintenanceStatus.ASSIGNED),
            MaintenanceStatus.ASSIGNED, Set.of(MaintenanceStatus.IN_PROGRESS),
            MaintenanceStatus.IN_PROGRESS, Set.of(MaintenanceStatus.RESOLVED),
            MaintenanceStatus.REJECTED, Set.of(),
            MaintenanceStatus.RESOLVED, Set.of()
    );

    @Transactional
    public MaintenanceRequest createMaintenance(Long assetId, String description, Employee by) {
        var asset = findById(assetId);
        var req = MaintenanceRequest.builder()
                .asset(asset).reportedBy(by).description(description)
                .status(MaintenanceStatus.PENDING).build();
        maintenanceRepo.save(req);
        logService.log(by, "MAINTENANCE_REQUESTED", "MaintenanceRequest", req.getId(), asset.getAssetTag());
        return req;
    }

    @Transactional
    public MaintenanceRequest updateMaintenanceStatus(Long reqId, MaintenanceStatus newStatus,
                                                       Long technicianId, String notes, String condition, Employee by) {
        var req = maintenanceRepo.findById(reqId).orElseThrow(() -> ApiException.notFound("MaintenanceRequest"));
        if (!MAINT_TRANSITIONS.getOrDefault(req.getStatus(), Set.of()).contains(newStatus))
            throw ApiException.badRequest("Cannot transition from " + req.getStatus() + " to " + newStatus);

        req.setStatus(newStatus);

        switch (newStatus) {
            case APPROVED -> {
                req.setApprovedBy(by);
                // RULE: asset flips to UNDER_MAINTENANCE on approval
                req.getAsset().setStatus(AssetStatus.UNDER_MAINTENANCE);
                assetRepo.save(req.getAsset());
            }
            case REJECTED -> req.setRejectionReason(notes);
            case ASSIGNED -> {
                if (technicianId == null) throw ApiException.badRequest("Technician required");
                req.setTechnician(findEmployee(technicianId));
            }
            case RESOLVED -> {
                req.setResolvedDate(LocalDate.now());
                req.setResolutionNotes(notes);
                if (condition != null) req.setPostMaintenanceCondition(AssetCondition.valueOf(condition));
                // RULE: asset reverts to AVAILABLE on resolution
                req.getAsset().setStatus(AssetStatus.AVAILABLE);
                req.getAsset().setCondition(condition != null ? AssetCondition.valueOf(condition) : AssetCondition.GOOD);
                assetRepo.save(req.getAsset());
            }
            default -> {}
        }

        maintenanceRepo.save(req);
        logService.log(by, "MAINTENANCE_" + newStatus, "MaintenanceRequest", reqId, req.getAsset().getAssetTag());
        return req;
    }

    // ── Booking ──

    @Transactional
    public Booking createBooking(Long assetId, LocalDate date, java.time.LocalTime start, java.time.LocalTime end, String purpose, Employee by) {
        var asset = findById(assetId);
        if (!asset.isBookable()) throw ApiException.badRequest("Asset is not bookable");
        if (bookingRepo.existsOverlap(assetId, date, start, end))
            throw ApiException.conflict("Time slot " + start + "-" + end + " overlaps with existing booking on " + date);

        var booking = Booking.builder()
                .asset(asset).bookedBy(by).bookingDate(date)
                .startTime(start).endTime(end).purpose(purpose)
                .status(BookingStatus.CONFIRMED).build();
        bookingRepo.save(booking);
        return booking;
    }

    // ── Status change ──

    @Transactional
    public Asset changeStatus(Long assetId, AssetStatus newStatus, Employee by) {
        var asset = findById(assetId);
        validateTransition(asset.getStatus(), newStatus);
        asset.setStatus(newStatus);
        if (newStatus == AssetStatus.AVAILABLE) asset.setCurrentAssignee(null);
        assetRepo.save(asset);
        logService.log(by, "STATUS_CHANGED", "Asset", assetId, asset.getAssetTag() + " → " + newStatus);
        return asset;
    }

    // ── Helpers ──
    private Employee findEmployee(Long id) {
        return employeeRepo.findById(id).orElseThrow(() -> ApiException.notFound("Employee"));
    }
}
