package com.mindbridge.mindbridge.controller;

import com.mindbridge.mindbridge.model.*;
import com.mindbridge.mindbridge.service.CommentaireService;
import com.mindbridge.mindbridge.security.JwtUtils;
import com.mindbridge.mindbridge.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/commentaires")
@RequiredArgsConstructor
public class CommentaireController {

    private final CommentaireService commentaireService;
    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;

    // Ajouter commentaire — Enseignant
    @PostMapping
    @PreAuthorize("hasAuthority('ENSEIGNANT')")
    public ResponseEntity<?> addCommentaire(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, String> body) {
        try {
            String email = jwtUtils.getEmailFromToken(authHeader.substring(7));
            User enseignant = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Commentaire commentaire = commentaireService.addCommentaire(
                    enseignant.getId(),
                    UUID.fromString(body.get("childId")),
                    body.get("contenu")
            );
            return ResponseEntity.ok(commentaire);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Voir commentaires enfant — Enseignant + Parent (lecture seule)
    @GetMapping("/child/{childId}")
    public ResponseEntity<?> getCommentaires(@PathVariable UUID childId) {
        try {
            return ResponseEntity.ok(
                    commentaireService.getCommentairesByChild(childId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Modifier commentaire — Enseignant seulement
    @PutMapping("/{commentaireId}")
    @PreAuthorize("hasAuthority('ENSEIGNANT')")
    public ResponseEntity<?> updateCommentaire(
            @RequestHeader("Authorization") String authHeader,
            @PathVariable UUID commentaireId,
            @RequestBody Map<String, String> body) {
        try {
            String email = jwtUtils.getEmailFromToken(authHeader.substring(7));
            User enseignant = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
            Commentaire commentaire = commentaireService.updateCommentaire(
                    commentaireId,
                    enseignant.getId(),
                    body.get("contenu")
            );
            return ResponseEntity.ok(commentaire);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Supprimer commentaire — Enseignant seulement
    @DeleteMapping("/{commentaireId}")
    @PreAuthorize("hasAuthority('ENSEIGNANT')")
    public ResponseEntity<?> deleteCommentaire( @RequestHeader("Authorization") String authHeader,
        @PathVariable UUID commentaireId) {
        try {
            String email = jwtUtils.getEmailFromToken(authHeader.substring(7));
            User enseignant = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
            commentaireService.deleteCommentaire(commentaireId, enseignant.getId());
            return ResponseEntity.ok(Map.of("message", "Commentaire supprimé"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
