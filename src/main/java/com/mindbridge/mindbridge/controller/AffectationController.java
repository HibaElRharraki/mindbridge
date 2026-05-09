package com.mindbridge.mindbridge.controller;

import com.mindbridge.mindbridge.model.*;
import com.mindbridge.mindbridge.service.AffectationService;
import com.mindbridge.mindbridge.security.JwtUtils;
import com.mindbridge.mindbridge.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/affectations")
@RequiredArgsConstructor
public class AffectationController {

    private final AffectationService affectationService;
    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;

    // Affecter enfant à enseignant — Admin
    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> assign(@RequestBody Map<String, String> body) {
        try {
            Affectation affectation = affectationService.assign(
                    UUID.fromString(body.get("childId")),
                    UUID.fromString(body.get("enseignantId"))
            );
            return ResponseEntity.ok(affectation);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Supprimer affectation — Admin
    @DeleteMapping("/{affectationId}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> remove(@PathVariable UUID affectationId) {
        try {
            affectationService.remove(affectationId);
            return ResponseEntity.ok(Map.of("message", "Affectation supprimée"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Voir enfants affectés à enseignant connecté
    @GetMapping("/mes-enfants")
    @PreAuthorize("hasAuthority('ENSEIGNANT')")
    public ResponseEntity<?> getMesEnfants(
            @RequestHeader("Authorization") String authHeader) {
        try {
            String email = jwtUtils.getEmailFromToken(authHeader.substring(7));
            User enseignant = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            return ResponseEntity.ok(
                    affectationService.getChildrenByEnseignant(enseignant.getId()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Voir toutes les affectations — Admin
    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> getAllAffectations() {
        try {
            return ResponseEntity.ok(affectationService.getAllAffectations());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Voir enseignants d'un enfant
    @GetMapping("/child/{childId}/enseignants")
    public ResponseEntity<?> getEnseignantsByChild(@PathVariable UUID childId) {
        try {
            return ResponseEntity.ok(
                    affectationService.getEnseignantsByChild(childId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
