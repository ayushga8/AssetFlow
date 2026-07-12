package com.assetflow.service;

import com.assetflow.entity.Allocation;
import com.assetflow.enums.AllocationStatus;
import com.assetflow.repository.AllocationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class OverdueScheduler {
    private final AllocationRepository allocationRepo;
    private final NotificationService notifService;

    @Scheduled(fixedRate = 3600000) // every hour
    @Transactional
    public void flagOverdue() {
        List<Allocation> overdue = allocationRepo
                .findByStatusAndExpectedReturnDateBefore(AllocationStatus.ACTIVE, LocalDate.now());
        for (var a : overdue) {
            a.setStatus(AllocationStatus.OVERDUE);
            notifService.send(a.getEmployee(), "Overdue Asset Return",
                    "Asset " + a.getAsset().getAssetTag() + " was due on " + a.getExpectedReturnDate(),
                    "ALLOCATION", a.getId());
        }
        if (!overdue.isEmpty()) {
            allocationRepo.saveAll(overdue);
            log.info("Flagged {} overdue allocations", overdue.size());
        }
    }
}
