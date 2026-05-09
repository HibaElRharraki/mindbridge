package com.mindbridge.mindbridge.controller;

import com.mindbridge.mindbridge.model.*;
import com.mindbridge.mindbridge.service.NotificationService;
import com.mindbridge.mindbridge.security.JwtUtils;
import com.mindbridge.mindbridge.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;

    // Voir toutes les notifications
    @GetMapping
    public ResponseEntity<?> getAll(
            @RequestHeader("Authorization") String authHeader) {
        try {
            String email = jwtUtils.getEmailFromToken(authHeader.substring(7));
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            return ResponseEntity.ok(notificationService.getAll(user.getId()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Voir notifications non lues
    @GetMapping("/unread")
    public ResponseEntity<?> getUnread(
            @RequestHeader("Authorization") String authHeader) {
        try {
            String email = jwtUtils.getEmailFromToken(authHeader.substring(7));
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            return ResponseEntity.ok(notificationService.getUnread(user.getId()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Marquer une notification comme lue
    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<?> markAsRead(@PathVariable UUID notificationId) {
        try {
            return ResponseEntity.ok(notificationService.markAsRead(notificationId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Marquer toutes comme lues
    @PatchMapping("/read-all")
    public ResponseEntity<?> markAllAsRead(
            @RequestHeader("Authorization") String authHeader) {
        try {
            String email = jwtUtils.getEmailFromToken(authHeader.substring(7));
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            notificationService.markAllAsRead(user.getId());
            return ResponseEntity.ok(Map.of("message", "Toutes les notifications lues"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
