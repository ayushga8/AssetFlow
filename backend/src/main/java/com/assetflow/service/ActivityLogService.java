package com.assetflow.service;

import com.assetflow.entity.ActivityLog;
import com.assetflow.entity.Employee;
import com.assetflow.repository.ActivityLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ActivityLogService {
    private final ActivityLogRepository repo;

    public void log(Employee by, String action, String entityType, Long entityId, String details) {
        repo.save(ActivityLog.builder()
                .performedBy(by).action(action).entityType(entityType)
                .entityId(entityId).details(details).build());
    }
}
