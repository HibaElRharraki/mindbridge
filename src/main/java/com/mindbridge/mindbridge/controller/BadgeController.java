package com.mindbridge.mindbridge.controller;

import com.mindbridge.mindbridge.service.BadgeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/badges")
@RequiredArgsConstructor
public class BadgeController {

    private final BadgeService badgeService;

    // Voir badges d'un enfant
    @GetMapping("/child/{childId}")
    @PreAuthorize("hasAnyAuthority('PARENT', 'ENSEIGNANT', 'ADMIN')")
    public ResponseEntity<?> getBadges(@PathVariable UUID childId) {
        try {
            return ResponseEntity.ok(badgeService.getBadgesByChild(childId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Voir total points d'un enfant
    @GetMapping("/child/{childId}/points")
    public ResponseEntity<?> getTotalPoints(@PathVariable UUID childId) {
        try {
            return ResponseEntity.ok(
                Map.of("totalPoints", badgeService.getTotalPoints(childId)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}