package com.assetflow.controller;

import com.assetflow.entity.Employee;
import com.assetflow.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationRepository repo;

    @GetMapping
    public ResponseEntity<?> list(@AuthenticationPrincipal Employee me) {
        return ResponseEntity.ok(repo.findByRecipientIdOrderByCreatedAtDesc(me.getId()));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<?> unreadCount(@AuthenticationPrincipal Employee me) {
        return ResponseEntity.ok(Map.of("count", repo.countByRecipientIdAndReadFalse(me.getId())));
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<?> markRead(@PathVariable Long id) {
        var n = repo.findById(id).orElseThrow();
        n.setRead(true);
        repo.save(n);
        return ResponseEntity.ok(n);
    }

    @PutMapping("/read-all")
    public ResponseEntity<?> markAllRead(@AuthenticationPrincipal Employee me) {
        var notifs = repo.findByRecipientIdOrderByCreatedAtDesc(me.getId());
        notifs.forEach(n -> n.setRead(true));
        repo.saveAll(notifs);
        return ResponseEntity.ok(Map.of("marked", notifs.size()));
    }
}
