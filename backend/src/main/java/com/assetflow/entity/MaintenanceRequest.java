package com.assetflow.entity;

import com.assetflow.enums.AssetCondition;
import com.assetflow.enums.MaintenanceStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity @Table(name = "maintenance_requests")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MaintenanceRequest extends BaseEntity {
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "asset_id", nullable = false)
    @JsonIgnoreProperties({"currentAssignee"})
    private Asset asset;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "reported_by_id", nullable = false)
    @JsonIgnoreProperties({"department", "password"})
    private Employee reportedBy;

    private String description;

    @Enumerated(EnumType.STRING)
    private MaintenanceStatus status = MaintenanceStatus.PENDING;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "approved_by_id")
    @JsonIgnoreProperties({"department", "password"})
    private Employee approvedBy;

    private String rejectionReason;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "technician_id")
    @JsonIgnoreProperties({"department", "password"})
    private Employee technician;

    private LocalDate resolvedDate;
    private String resolutionNotes;

    @Enumerated(EnumType.STRING)
    private AssetCondition postMaintenanceCondition;
}
