package com.assetflow.repository;

import com.assetflow.entity.Asset;
import com.assetflow.enums.AssetStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AssetRepository extends JpaRepository<Asset, Long> {
    @Query("SELECT COALESCE(MAX(a.id), 0) FROM Asset a")
    Long findMaxId();

    List<Asset> findByStatus(AssetStatus status);
    List<Asset> findByCategoryId(Long categoryId);
    long countByStatus(AssetStatus status);
}
