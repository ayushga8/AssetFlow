package com.assetflow.entity;

import com.assetflow.enums.TransferStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "transfer_requests")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TransferRequest extends BaseEntity {
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "asset_id", nullable = false)
    @JsonIgnoreProperties({"currentAssignee"})
    private Asset asset;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "from_employee_id", nullable = false)
    @JsonIgnoreProperties({"department", "password"})
    private Employee fromEmployee;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "to_employee_id", nullable = false)
    @JsonIgnoreProperties({"department", "password"})
    private Employee toEmployee;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "requested_by_id", nullable = false)
    @JsonIgnoreProperties({"department", "password"})
    private Employee requestedBy;

    @Enumerated(EnumType.STRING)
    private TransferStatus status = TransferStatus.PENDING;

    private String reason;
    private String rejectionReason;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "approved_by_id")
    @JsonIgnoreProperties({"department", "password"})
    private Employee approvedBy;
}
