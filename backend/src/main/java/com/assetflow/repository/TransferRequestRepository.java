package com.assetflow.repository;

import com.assetflow.entity.TransferRequest;
import com.assetflow.enums.TransferStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransferRequestRepository extends JpaRepository<TransferRequest, Long> {
    List<TransferRequest> findByStatus(TransferStatus status);
}
