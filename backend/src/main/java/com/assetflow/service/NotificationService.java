package com.assetflow.service;

import com.assetflow.entity.Employee;
import com.assetflow.entity.Notification;
import com.assetflow.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository repo;

    public void send(Employee recipient, String title, String message, String refType, Long refId) {
        repo.save(Notification.builder()
                .recipient(recipient).title(title).message(message)
                .referenceType(refType).referenceId(refId).build());
    }
}
