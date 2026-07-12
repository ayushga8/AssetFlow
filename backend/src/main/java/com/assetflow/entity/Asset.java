package com.assetflow.entity;

import com.assetflow.enums.AssetCondition;
import com.assetflow.enums.AssetStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity @Table(name = "assets")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Asset extends BaseEntity {
    @Column(nullable = false, unique = true)
    private String assetTag; // AF-0001

    @Column(unique = true)
    private String serialNumber;

    @Column(nullable = false)
    private String name;

    private String description;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    @JsonIgnoreProperties({"assets"})
    private AssetCategory category;

    private LocalDate acquisitionDate;
    private BigDecimal acquisitionCost;

    @Enumerated(EnumType.STRING)
    private AssetCondition condition = AssetCondition.NEW;

    private String location;
    private String photoUrl;
    private boolean bookable = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssetStatus status = AssetStatus.AVAILABLE;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assignee_id")
    @JsonIgnoreProperties({"department", "password"})
    private Employee currentAssignee;
}
