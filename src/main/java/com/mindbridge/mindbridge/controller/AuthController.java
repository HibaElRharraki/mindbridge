package com.mindbridge.mindbridge.controller;

import com.mindbridge.mindbridge.model.*;
import com.mindbridge.mindbridge.service.AuthService;
import com.mindbridge.mindbridge.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtUtils jwtUtils;

    // Login — retourne token + infos user
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        try {
            String email = body.get("email");
            String token = authService.login(email, body.get("password"));
            User user = authService.getMe(email);
            return ResponseEntity.ok(Map.of(
                    "token", token,
                    "id", user.getId(),
                    "email", user.getEmail(),
                    "role", user.getRole(),
                    "createdAt", user.getCreatedAt()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Register — PARENT uniquement
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        try {
            User user = authService.register(
                    body.get("email"),
                    body.get("password"),
                    RoleEnum.PARENT
            );
            return ResponseEntity.ok(Map.of(
                    "message", "Compte cree avec succes",
                    "email", user.getEmail()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Créer compte enseignant — Admin
    @PostMapping("/create-enseignant")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> createEnseignant(@RequestBody Map<String, String> body) {
        try {
            User enseignant = authService.createEnseignant(
                    body.get("email"),
                    body.get("password")
            );
            return ResponseEntity.ok(Map.of(
                    "message", "Compte enseignant cree avec succes",
                    "email", enseignant.getEmail()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Voir profil user connecté
    @GetMapping("/me")
    public ResponseEntity<?> getMe(
            @RequestHeader("Authorization") String authHeader) {
        try {
            String email = jwtUtils.getEmailFromToken(authHeader.substring(7));
            User user = authService.getMe(email);
            return ResponseEntity.ok(Map.of(
                    "id", user.getId(),
                    "email", user.getEmail(),
                    "role", user.getRole(),
                    "createdAt", user.getCreatedAt()
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Modifier profil — retourne nouveau token si email change
    @PutMapping("/me")
    public ResponseEntity<?> updateMe(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, String> body) {
        try {
            String email = jwtUtils.getEmailFromToken(authHeader.substring(7));
            User user = authService.updateMe(email, body.get("email"));
            //new token
            String newToken = jwtUtils.generateJwtToken(
                    user.getEmail(), user.getRole().name());
            return ResponseEntity.ok(Map.of(
                    "id", user.getId(),
                    "email", user.getEmail(),
                    "role", user.getRole(),
                    "token", newToken
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Voir tous les users — Admin
    @GetMapping("/users")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> getAllUsers() {
        try {
            return ResponseEntity.ok(authService.getAllUsers().stream()
                    .map(u -> Map.of(
                            "id", u.getId(),
                            "email", u.getEmail(),
                            "role", u.getRole(),
                            "createdAt", u.getCreatedAt()
                    )).toList());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Voir users par role — Admin
    @GetMapping("/users/role/{role}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> getUsersByRole(@PathVariable RoleEnum role) {
        try {
            return ResponseEntity.ok(authService.getUsersByRole(role).stream()
                    .map(u -> Map.of(
                            "id", u.getId(),
                            "email", u.getEmail(),
                            "role", u.getRole(),
                            "createdAt", u.getCreatedAt()
                    )).toList());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Supprimer user — Admin
    @DeleteMapping("/users/{userId}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> deleteUser(@PathVariable UUID userId) {
        try {
            authService.deleteUser(userId);
            return ResponseEntity.ok(Map.of("message", "Utilisateur supprime"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Changer mot de passe
    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody Map<String, String> body) {
        try {
            String email = jwtUtils.getEmailFromToken(authHeader.substring(7));
            authService.changePassword(
                    email,
                    body.get("oldPassword"),
                    body.get("newPassword")
            );
            return ResponseEntity.ok(Map.of(
                    "message", "Mot de passe modifie avec succes"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
