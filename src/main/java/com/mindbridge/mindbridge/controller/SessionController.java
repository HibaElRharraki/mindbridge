package com.mindbridge.mindbridge.controller;

import com.mindbridge.mindbridge.dto.ExerciseDTO;
import com.mindbridge.mindbridge.model.*;
import com.mindbridge.mindbridge.service.SessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/sessions")
@RequiredArgsConstructor
public class SessionController {

    private final SessionService sessionService;

    // Recommander exercice pour enfant
    @GetMapping("/recommend/{childId}")
    @PreAuthorize("hasAnyAuthority('PARENT', 'ENSEIGNANT', 'ADMIN')")
    public ResponseEntity<?> recommend(@PathVariable UUID childId) {
        try {
            Exercise exercise = sessionService.getRecommendedExercise(childId);
            return ResponseEntity.ok(sessionService.toDTO(exercise));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Sauvegarder session après réponse
    @PostMapping
    @PreAuthorize("hasAnyAuthority('PARENT', 'ENSEIGNANT', 'ADMIN')")
    public ResponseEntity<?> saveSession(@RequestBody Map<String, String> body) {
        try {
            Session session = sessionService.saveSession(
                    UUID.fromString(body.get("childId")),
                    UUID.fromString(body.get("exerciceId")),
                    body.get("reponseEnfant"),
                    Integer.parseInt(body.get("tempsReponse"))
            );
            return ResponseEntity.ok(session);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Voir historique sessions enfant
    @GetMapping("/child/{childId}")
    @PreAuthorize("hasAnyAuthority('PARENT', 'ENSEIGNANT', 'ADMIN')")
    public ResponseEntity<?> getSessionsByChild(@PathVariable UUID childId) {
        try {
            return ResponseEntity.ok(sessionService.getSessionsByChild(childId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Voir dernières 3 sessions
    @GetMapping("/child/{childId}/last")
    @PreAuthorize("hasAnyAuthority('PARENT', 'ENSEIGNANT', 'ADMIN')")
    public ResponseEntity<?> getLastSessions(@PathVariable UUID childId) {
        try {
            return ResponseEntity.ok(sessionService.getLastSessions(childId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Voir state actuel enfant
    @GetMapping("/child/{childId}/state")
    @PreAuthorize("hasAnyAuthority('PARENT', 'ENSEIGNANT', 'ADMIN')")
    public ResponseEntity<?> getState(@PathVariable UUID childId) {
        try {
            Integer state = sessionService.calculateState(childId);
            String label = switch (state) {
                case 0 -> "FAIBLE";
                case 1 -> "MOYEN";
                default -> "FORT";
            };
            return ResponseEntity.ok(Map.of("state", state, "label", label));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Diagnostic — récupérer exercices
    @GetMapping("/diagnostic/{childId}")
    @PreAuthorize("hasAnyAuthority('PARENT', 'ENSEIGNANT', 'ADMIN')")
    public ResponseEntity<?> getDiagnosticExercises(@PathVariable UUID childId) {
        try {
            List<Exercise> exercises = sessionService.getDiagnosticExercises(childId);
            List<ExerciseDTO> dtos = exercises.stream()
                    .map(sessionService::toDTO)
                    .toList();
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Diagnostic — soumettre résultats
    @PostMapping("/diagnostic/{childId}")
    @PreAuthorize("hasAnyAuthority('PARENT', 'ENSEIGNANT', 'ADMIN')")
    public ResponseEntity<?> runDiagnostic(
            @PathVariable UUID childId,
            @RequestBody List<Map<String, Object>> reponses) {
        try {
            return ResponseEntity.ok(sessionService.runDiagnostic(childId, reponses));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
