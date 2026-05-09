package com.mindbridge.mindbridge.controller;

import com.mindbridge.mindbridge.model.*;
import com.mindbridge.mindbridge.service.ChildService;
import com.mindbridge.mindbridge.security.JwtUtils;
import com.mindbridge.mindbridge.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/children")
@RequiredArgsConstructor
public class ChildController {

    private final ChildService childService;
    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;

    // Créer profil enfant (Parent)
    @PostMapping
    @PreAuthorize("hasAuthority('PARENT')")
    public ResponseEntity<?> createChild(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, String> body) {
        try {
            String email = jwtUtils.getEmailFromToken(authHeader.substring(7));
            User parent = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Parent not found"));

            Child child = childService.createChild(
                    parent.getId(),
                    body.get("nom"),
                    Integer.parseInt(body.get("age")),
                    ProfilEnum.valueOf(body.get("profil"))
            );
            return ResponseEntity.ok(child);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Voir enfants du parent connecté
    @GetMapping
    @PreAuthorize("hasAuthority('PARENT')")
    public ResponseEntity<?> getMyChildren(
            @RequestHeader("Authorization") String authHeader) {
        try {
            String email = jwtUtils.getEmailFromToken(authHeader.substring(7));
            User parent = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Parent not found"));
            return ResponseEntity.ok(childService.getChildrenByParent(parent.getId()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Voir un enfant par ID
    @GetMapping("/{childId}")
    public ResponseEntity<?> getChild(@PathVariable UUID childId) {
        try {
            return ResponseEntity.ok(childService.getChildById(childId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Voir tous les enfants — Admin
    @GetMapping("/all")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> getAllChildren() {
      try {
        return ResponseEntity.ok(childService.getAllChildren());
      } catch (Exception e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
      }
    } 

    // Voir enfants affectés — Enseignant
    @GetMapping("/mes-enfants")
    @PreAuthorize("hasAuthority('ENSEIGNANT')")
        public ResponseEntity<?> getMesEnfantsEnseignant(
        @RequestHeader("Authorization") String authHeader) {
      try {
        String email = jwtUtils.getEmailFromToken(authHeader.substring(7));
        User enseignant = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(
                childService.getChildrenByEnseignant(enseignant.getId()));
      } catch (Exception e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
      }
   }

    // Modifier profil enfant
    @PutMapping("/{childId}")
    @PreAuthorize("hasAnyAuthority('PARENT', 'ADMIN')")
    public ResponseEntity<?> updateChild(
            @PathVariable UUID childId,
            @RequestBody Map<String, String> body) {
        try {
            Child child = childService.updateChild(
                    childId,
                    body.get("nom"),
                    Integer.parseInt(body.get("age"))
            );
            return ResponseEntity.ok(child);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Supprimer profil enfant
    @DeleteMapping("/{childId}")
    @PreAuthorize("hasAuthority('PARENT')")
    public ResponseEntity<?> deleteChild(@PathVariable UUID childId) {
        try {
            childService.deleteChild(childId);
            return ResponseEntity.ok(Map.of("message", "Enfant supprimé avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/{childId}/niveau")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> updateNiveau(
        @PathVariable UUID childId,
        @RequestBody Map<String, String> body) {
      try {
        return ResponseEntity.ok(childService.updateNiveau(
                childId,
                DifficulteEnum.valueOf(body.get("niveau"))
        ));
     } catch (Exception e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
     }
    }



}
