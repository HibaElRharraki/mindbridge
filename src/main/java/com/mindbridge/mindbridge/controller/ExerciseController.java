package com.mindbridge.mindbridge.controller;

import com.mindbridge.mindbridge.model.*;
import com.mindbridge.mindbridge.service.ExerciseService;
import com.mindbridge.mindbridge.security.JwtUtils;
import com.mindbridge.mindbridge.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/exercises")
@RequiredArgsConstructor
public class ExerciseController {

    private final ExerciseService exerciseService;
    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;

    // Créer exercice — Admin
    @PostMapping(consumes = "multipart/form-data")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> createExercise(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam String titre,
            @RequestParam ExerciseTypeEnum type,
            @RequestParam DifficulteEnum difficulte,
            @RequestParam ProfilEnum profilCible,
            @RequestParam String contenu,
            @RequestParam String reponse,
            @RequestParam(required = false) MultipartFile image,
            @RequestParam(required = false) MultipartFile audio ) {
        try {
            String email = jwtUtils.getEmailFromToken(authHeader.substring(7));
            User admin = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            Exercise exercise = exerciseService.createExercise(
                    admin.getId(), titre, type, difficulte,
                    profilCible, contenu, reponse, image,audio);
            return ResponseEntity.ok(exercise);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Proposer exercice — Enseignant
    @PostMapping(value = "/propose", consumes = "multipart/form-data")
    @PreAuthorize("hasAuthority('ENSEIGNANT')")
    public ResponseEntity<?> proposeExercise(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam String titre,
            @RequestParam ExerciseTypeEnum type,
            @RequestParam DifficulteEnum difficulte,
            @RequestParam ProfilEnum profilCible,
            @RequestParam String contenu,
            @RequestParam String reponse,
            @RequestParam(required = false) MultipartFile image,
            @RequestParam(required = false) MultipartFile audio ) {
        try {
            String email = jwtUtils.getEmailFromToken(authHeader.substring(7));
            User enseignant = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            Exercise exercise = exerciseService.proposeExercise(
                    enseignant.getId(), titre, type, difficulte,
                    profilCible, contenu, reponse, image,audio);
            return ResponseEntity.ok(exercise);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Valider exercice — Admin
    @PatchMapping("/{exerciseId}/validate")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> validateExercise(@PathVariable UUID exerciseId) {
        try {
            return ResponseEntity.ok(exerciseService.validateExercise(exerciseId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Rejeter exercice — Admin
    @PatchMapping("/{exerciseId}/reject")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> rejectExercise(@PathVariable UUID exerciseId) {
        try {
            exerciseService.rejectExercise(exerciseId);
            return ResponseEntity.ok(Map.of("message", "Exercice rejeté"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Voir exercices EN_ATTENTE — Admin
    @GetMapping("/pending")
    public ResponseEntity<?> getPending() {
        return ResponseEntity.ok(exerciseService.getPendingExercises());
    }

    // Voir exercices ACTIF
    @GetMapping("/active")
    public ResponseEntity<?> getActive() {
        return ResponseEntity.ok(exerciseService.getActiveExercises());
    }

    // Voir exercices par profil + difficulté
    @GetMapping("/child")
    public ResponseEntity<?> getForChild(
            @RequestParam ProfilEnum profil,
            @RequestParam DifficulteEnum difficulte) {
        return ResponseEntity.ok(exerciseService.getExercisesForChild(profil, difficulte));
    }

    // Voir exercices proposés par enseignant connecté
    @GetMapping("/mes-exercices")
    @PreAuthorize("hasAuthority('ENSEIGNANT')")
    public ResponseEntity<?> getMesExercices(
            @RequestHeader("Authorization") String authHeader) {
        try {
            String email = jwtUtils.getEmailFromToken(authHeader.substring(7));
            User enseignant = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            return ResponseEntity.ok(
                    exerciseService.getExercisesByEnseignant(enseignant.getId()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }


    @DeleteMapping("/{exerciseId}/rejete")
    @PreAuthorize("hasAuthority('ENSEIGNANT')")
    public ResponseEntity<?> deleteRejectedExercise(
        @PathVariable UUID exerciseId,
        @RequestHeader("Authorization") String authHeader) {
      try {
        String email = jwtUtils.getEmailFromToken(authHeader.substring(7));
        User enseignant = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        exerciseService.deleteRejectedExercise(exerciseId, enseignant.getId());
        return ResponseEntity.ok(Map.of("message", "Exercice supprimé"));
      } catch (Exception e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
      }
   }

    // Modifier exercice — Admin
    @PutMapping("/{exerciseId}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> updateExercise(
            @PathVariable UUID exerciseId,
            @RequestBody Map<String, String> body) {
        try {
            Exercise exercise = exerciseService.updateExercise(
                    exerciseId,
                    body.get("titre"),
                    body.get("contenu"),
                    body.get("reponse"));
            return ResponseEntity.ok(exercise);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Supprimer exercice — Admin
    @DeleteMapping("/{exerciseId}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> deleteExercise(@PathVariable UUID exerciseId) {
        try {
            exerciseService.deleteExercise(exerciseId);
            return ResponseEntity.ok(Map.of("message", "Exercice supprimé"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/types")
    public ResponseEntity<?> getTypes() {
       return ResponseEntity.ok(ExerciseTypeEnum.values());
    }

    @GetMapping("/profils")
    public ResponseEntity<?> getProfils() {
       return ResponseEntity.ok(ProfilEnum.values());
    } 

    @GetMapping("/niveaux")
    public ResponseEntity<?> getNiveaux() {
        return ResponseEntity.ok(DifficulteEnum.values());
    }
}
