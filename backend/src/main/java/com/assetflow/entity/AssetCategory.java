package com.assetflow.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name = "asset_categories")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AssetCategory extends BaseEntity {
    @Column(nullable = false, unique = true)
    private String name;

    private String description;

    @Column(columnDefinition = "TEXT")
    private String customFields; // ponytail: JSON string, no need for jsonb type in hackathon
}
