package com.mindbridge.mindbridge.controller;

import com.mindbridge.mindbridge.model.*;
import com.mindbridge.mindbridge.repository.*;
import com.mindbridge.mindbridge.service.SessionService;
import com.mindbridge.mindbridge.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatistiquesController {

    private final SessionRepository sessionRepository;
    private final ChildRepository childRepository;
    private final ExerciseRepository exerciseRepository;
    private final UserRepository userRepository;
    private final BadgeRepository badgeRepository;
    private final AffectationRepository affectationRepository;
    private final SessionService sessionService;
    private final JwtUtils jwtUtils;

    // Dashboard enfant — progression
    @GetMapping("/child/{childId}")
    @PreAuthorize("hasAnyAuthority('PARENT', 'ENSEIGNANT', 'ADMIN')")
    public ResponseEntity<?> getChildStats(@PathVariable UUID childId) {
        try {
            Child child = childRepository.findById(childId)
                    .orElseThrow(() -> new RuntimeException("Enfant not found"));

            List<Session> sessions = sessionRepository
                    .findByChildOrderByCreatedAtDesc(child);

            // Score moyen
            double avgScore = sessions.stream()
                    .mapToDouble(Session::getScore)
                    .average().orElse(0.0);

            // Temps réponse moyen
            double avgTemps = sessions.stream()
                    .mapToDouble(Session::getTempsReponse)
                    .average().orElse(0.0);

            // Total badges
            List<Badge> badges = badgeRepository.findByChild(child);
            int totalPoints = badges.stream()
                    .mapToInt(Badge::getPoints)
                    .sum();

            // State actuel
            Integer state = sessionService.calculateState(childId);
            String stateLabel = switch (state) {
                case 0 -> "FAIBLE";
                case 1 -> "MOYEN";
                default -> "FORT";
            };

            // Evolution scores (dernières 10 sessions)
            List<Map<String, Object>> evolution = sessions.stream()
                    .limit(10)
                    .map(s -> {
                        Map<String, Object> map = new LinkedHashMap<>();
                        map.put("date", s.getCreatedAt());
                        map.put("score", s.getScore());
                        map.put("tempsReponse", s.getTempsReponse());
                        map.put("feedback", s.getFeedback());
                        map.put("difficulte", s.getExercise().getDifficulte());
                        return map;
                    })
                    .collect(Collectors.toList());

                Map<String, Object> result = new LinkedHashMap<>();
                result.put("childId", childId);
                result.put("nom", child.getNom());
                result.put("profil", child.getProfil());
                result.put("niveauActuel", child.getNiveauActuel());
                result.put("avgScore", Math.round(avgScore * 10.0) / 10.0);
                result.put("avgTemps", Math.round(avgTemps * 10.0) / 10.0);
                result.put("totalSessions", sessions.size());
                result.put("totalBadges", badges.size());
                result.put("totalPoints", totalPoints);
                result.put("stateLabel", stateLabel);
                result.put("evolution", evolution);
                return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Dashboard enseignant — stats groupe
    @GetMapping("/enseignant")
    @PreAuthorize("hasAuthority('ENSEIGNANT')")
    public ResponseEntity<?> getEnseignantStats(
            @RequestHeader("Authorization") String authHeader) {
        try {
            String email = jwtUtils.getEmailFromToken(authHeader.substring(7));
            User enseignant = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Enfants affectés
            List<Child> children = affectationRepository
                    .findByEnseignant(enseignant)
                    .stream()
                    .map(Affectation::getChild)
                    .toList();

            // Stats par enfant
            List<Map<String, Object>> childrenStats = children.stream()
                    .map(child -> {
                        List<Session> sessions = sessionRepository
                                .findByChildOrderByCreatedAtDesc(child);
                        double avg = sessions.stream()
                                .mapToDouble(Session::getScore)
                                .average().orElse(0.0);
                        double avgTemps = sessions.stream()
                                .mapToDouble(Session::getTempsReponse)
                                .average().orElse(0.0);
                        Map<String, Object> map = new LinkedHashMap<>();
                        map.put("childId", child.getId());
                        map.put("nom", child.getNom());
                        map.put("profil", child.getProfil());
                        map.put("avgScore", Math.round(avg * 10.0) / 10.0);
                        map.put("avgTemps", Math.round(avgTemps * 10.0) / 10.0);
                        map.put("totalSessions", sessions.size());
                        map.put("niveau", child.getNiveauActuel());
                        return map;
                    })
                    .collect(Collectors.toList());

            // Moyenne globale groupe
            double groupAvg = childrenStats.stream()
                    .mapToDouble(m -> (Double) m.get("avgScore"))
                    .average().orElse(0.0);

            return ResponseEntity.ok(Map.of(
                    "totalEnfants", children.size(),
                    "groupAvgScore", Math.round(groupAvg * 10.0) / 10.0,
                    "children", childrenStats
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Dashboard Admin — stats globales
    @GetMapping("/admin")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> getAdminStats() {
        try {
            long totalUsers = userRepository.count();
            long totalChildren = childRepository.count();
            long totalExercises = exerciseRepository.count();
            long totalSessions = sessionRepository.count();

            long pendingExercises = exerciseRepository
                    .countByStatus(StatusEnum.EN_ATTENTE);

            List<Map<String, Object>> statsByProfil = Arrays.stream(ProfilEnum.values())
                    .map(profil -> {
                        List<Child> children = childRepository.findByProfil(profil);
                          List<Session> allSessions = children.isEmpty() ? 
                            List.of() : 
                            sessionRepository.findByChildrenIn(children);

                        double avgScore = allSessions.stream()
                                 .mapToDouble(Session::getScore)
                                 .average().orElse(0.0);

                        Map<String, Object> map = new LinkedHashMap<>();
                        map.put("profil", profil);
                        map.put("totalEnfants", children.size());
                        map.put("avgScore", Math.round(avgScore * 10.0) / 10.0);
                        return map;
                })
                .collect(Collectors.toList());

            return ResponseEntity.ok(Map.of(
                    "totalUsers", totalUsers,
                    "totalChildren", totalChildren,
                    "totalExercises", totalExercises,
                    "totalSessions", totalSessions,
                    "pendingExercises", pendingExercises,
                    "statsByProfil", statsByProfil
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}