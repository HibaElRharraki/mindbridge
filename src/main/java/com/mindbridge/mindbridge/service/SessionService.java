package com.mindbridge.mindbridge.service;

import com.mindbridge.mindbridge.dto.ExerciseDTO;
import com.mindbridge.mindbridge.model.*;
import com.mindbridge.mindbridge.repository.*;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;
import java.util.UUID;
import java.util.Map;

@Service
public class SessionService {

    private final SessionRepository sessionRepository;
    private final ChildRepository childRepository;
    private final ExerciseRepository exerciseRepository;
    private final BadgeRepository badgeRepository;
    private final QLearningService qLearningService;
    private final NotificationService notificationService;

    public SessionService(SessionRepository sessionRepository,
                          ChildRepository childRepository,
                          ExerciseRepository exerciseRepository,
                          BadgeRepository badgeRepository,
                          QLearningService qLearningService,
                          @Lazy NotificationService notificationService) {
        this.sessionRepository = sessionRepository;
        this.childRepository = childRepository;
        this.exerciseRepository = exerciseRepository;
        this.badgeRepository = badgeRepository;
        this.qLearningService = qLearningService;
        this.notificationService = notificationService;
    }

    // Calculer state actuel de l'enfant
    public Integer calculateState(UUID childId) {
        Child child = childRepository.findById(childId)
                .orElseThrow(() -> new RuntimeException("Enfant not found"));

        List<Session> lastSessions = sessionRepository
                .findTop3ByChildOrderByCreatedAtDesc(child);

        if (lastSessions.isEmpty()) {
            return switch (child.getNiveauActuel()) {
                case FACILE -> 0;
                case MOYEN -> 1;
                case DIFFICILE -> 2;
            };
        }

        double avgScore = lastSessions.stream()
                .mapToDouble(Session::getScore)
                .average()
                .orElse(0.0);

        if (avgScore < 40) return 0;
        else if (avgScore < 75) return 1;
        else return 2;
    }

    // Calculer reward
    public Float calculateReward(Float scoreBefore, Float scoreAfter, int seuil) {
        if (scoreAfter > scoreBefore + seuil) return 1.0f;
        else if (scoreAfter < scoreBefore - seuil) return -1.0f;
        else return 0.0f;
    }

    // Lancer session — recommander exercice via Q-learning
    public Exercise getRecommendedExercise(UUID childId) {
        Child child = childRepository.findById(childId)
                .orElseThrow(() -> new RuntimeException("Enfant not found"));

        Integer state = calculateState(childId);
        String action = qLearningService.recommend(child.getProfil().name(), state);

        DifficulteEnum difficulte = switch (action) {
            case "0" -> DifficulteEnum.FACILE;
            case "2" -> DifficulteEnum.DIFFICILE;
            default -> DifficulteEnum.MOYEN;
        };

        List<Exercise> exercises = exerciseRepository.findNotDoneByChild(
                childId, child.getProfil(), difficulte, StatusEnum.ACTIF);

        if (exercises.isEmpty()) {
            exercises = exerciseRepository.findByProfilCibleAndDifficulteAndStatus(
                    child.getProfil(), difficulte, StatusEnum.ACTIF);
        }

        if (exercises.isEmpty()) {
            throw new RuntimeException("Aucun exercice disponible");
        }

        int randomIndex = (int) (Math.random() * exercises.size());
        return exercises.get(randomIndex);
    }

    // Sauvegarder session après réponse enfant
    @Transactional
    public Session saveSession(UUID childId, UUID exerciceId,
                                String reponseEnfant,
                                Integer tempsReponse) {
        Child child = childRepository.findById(childId)
                .orElseThrow(() -> new RuntimeException("Enfant not found"));
        Exercise exercise = exerciseRepository.findById(exerciceId)
                .orElseThrow(() -> new RuntimeException("Exercise not found"));

        Integer stateAvant = calculateState(childId);
        Integer actionChoisie = switch (exercise.getDifficulte()) {
            case FACILE -> 0;
            case MOYEN -> 1;
            case DIFFICILE -> 2;
        };

        // Calculer score précédent
        List<Session> lastSessions = sessionRepository
                .findTop3ByChildOrderByCreatedAtDesc(child);
        Float scoreBefore = lastSessions.isEmpty() ? 0f :
                (float) lastSessions.stream()
                        .mapToDouble(Session::getScore)
                        .average().orElse(0.0);

        // Spring Boot يحسب score
        Float score = calculateScore(
                reponseEnfant,
                exercise.getReponse(),
                exercise.getType()
        );

        // Spring Boot يحسب feedback
        String feedback = generateFeedback(score, tempsReponse, child.getProfil());

        Float reward = calculateReward(scoreBefore, score, 5);

        Session session = Session.builder()
                .child(child)
                .exercise(exercise)
                .score(score)
                .tempsReponse(tempsReponse)
                .stateAvant(stateAvant)
                .actionChoisie(actionChoisie)
                .reward(reward)
                .feedback(feedback)
                .build();

        Session saved = sessionRepository.save(session);

        // Mettre à jour Q-table via Flask
        Integer nextState = calculateState(childId);
        qLearningService.updateQ(
                child.getProfil().name(),
                stateAvant, actionChoisie, reward, nextState);

        // Update niveau actuel enfant progressivement
        updateNiveauIfNeeded(child, nextState);

        // Attribuer badge si score >= 80
        if (score >= 80) {
            awardBadge(child, score);
        }

        // Notifier parent fin de session
        notificationService.send(
                child.getParent().getId(),
                child.getNom() + " a terminé une session — score: " + score + "%",
                NotifTypeEnum.SESSION_TERMINEE
        );

        return saved;
    }

    // Générer feedback
    private String generateFeedback(Float score, Integer tempsReponse, ProfilEnum profil) {
          int seuilRapide = switch (profil) {
          case TDAH -> 10;        // max 15 sec — rapide = <= 10
          case DYSLEXIE -> 20;    // tempse mesure silencieux
          case TRISOMIE21 -> 30;  // pas de pression
          };
        if (score == 100f && tempsReponse <= seuilRapide) {
            return switch (profil) {
                case TRISOMIE21 -> "Bravo! Tu as tout bon!";
                case DYSLEXIE -> "Excellent! Très rapide!";
                case TDAH -> "Incroyable! Super rapide!";
            };
        } else if (score == 100f) {
            return switch (profil) {
                case TRISOMIE21 -> "Bravo! C'est bien!";
                case DYSLEXIE -> "Excellent! Bien réfléchi!";
                case TDAH -> "Bien! Continue!";
            };
        } else if (score >= 80f) {
            return switch (profil) {
                case TRISOMIE21 -> "C'est bien!";
                case DYSLEXIE -> "Bien joué!";
                case TDAH -> "Bien fait!";
            };
        } else if (score >= 50f) {
            return switch (profil) {
                case TRISOMIE21 -> "Tu peux le faire!";
                case DYSLEXIE -> "Pas grave, continue!";
                case TDAH -> "Continue d'essayer!";
            };
        } else {
            return switch (profil) {
                case TRISOMIE21 -> "Essaie encore!";
                case DYSLEXIE -> "Une autre fois!";
                case TDAH -> "Presque!";
            };
        }
    }

    // Update niveau progressivement
    private void updateNiveauIfNeeded(Child child, Integer nextState) {
        DifficulteEnum niveauActuel = child.getNiveauActuel();
        DifficulteEnum nouveauNiveau = niveauActuel;

        if (nextState == 2) {
            if (niveauActuel == DifficulteEnum.FACILE)
                nouveauNiveau = DifficulteEnum.MOYEN;
            else if (niveauActuel == DifficulteEnum.MOYEN)
                nouveauNiveau = DifficulteEnum.DIFFICILE;
        } else if (nextState == 0) {
            if (niveauActuel == DifficulteEnum.DIFFICILE)
                nouveauNiveau = DifficulteEnum.MOYEN;
            else if (niveauActuel == DifficulteEnum.MOYEN)
                nouveauNiveau = DifficulteEnum.FACILE;
        }

        if (nouveauNiveau != niveauActuel) {
            child.setNiveauActuel(nouveauNiveau);
            childRepository.save(child);
        }
    }

    // Attribuer badge
    private void awardBadge(Child child, Float score) {
        String badgeType = score >= 100 ? "PARFAIT" :
                           score >= 90  ? "EXCELLENT" : "BIEN";
        int points = score >= 100 ? 30 : score >= 90 ? 20 : 10;

        Badge badge = Badge.builder()
                .child(child)
                .badgeType(badgeType)
                .points(points)
                .build();
        badgeRepository.save(badge);

        notificationService.send(
                child.getParent().getId(),
                child.getNom() + " a gagné un badge " + badgeType + "!",
                NotifTypeEnum.BADGE_GAGNE
        );
    }

    // Test diagnostique — exercices
    public List<Exercise> getDiagnosticExercises(UUID childId) {
        Child child = childRepository.findById(childId)
                .orElseThrow(() -> new RuntimeException("Enfant not found"));

        if (child.getDiagnosticFait()) {
            throw new RuntimeException("Test diagnostique déjà effectué");
        }

        List<Exercise> exercises = new java.util.ArrayList<>();

        List<Exercise> facile = exerciseRepository
                .findByProfilCibleAndDifficulteAndStatus(
                        child.getProfil(), DifficulteEnum.FACILE, StatusEnum.ACTIF);
        List<Exercise> moyen = exerciseRepository
                .findByProfilCibleAndDifficulteAndStatus(
                        child.getProfil(), DifficulteEnum.MOYEN, StatusEnum.ACTIF);
        List<Exercise> difficile = exerciseRepository
                .findByProfilCibleAndDifficulteAndStatus(
                        child.getProfil(), DifficulteEnum.DIFFICILE, StatusEnum.ACTIF);

        if (facile.size() >= 2) exercises.addAll(facile.subList(0, 2));
        else exercises.addAll(facile);

        if (moyen.size() >= 2) exercises.addAll(moyen.subList(0, 2));
        else exercises.addAll(moyen);

        if (!difficile.isEmpty()) exercises.add(difficile.get(0));

        if (exercises.isEmpty()) {
            throw new RuntimeException("Aucun exercice disponible pour le diagnostic");
        }

        return exercises;
    }

    // Test diagnostique — soumettre résultats
    @Transactional
    public Map<String, Object> runDiagnostic(UUID childId,
                                              List<Map<String, Object>> reponses) {
        Child child = childRepository.findById(childId)
                .orElseThrow(() -> new RuntimeException("Enfant not found"));

        if (child.getDiagnosticFait()) {
            throw new RuntimeException("Test diagnostique déjà effectué");
        }

        // Spring Boot يجيب reponseCorrecte من BDD
        double avgScore = reponses.stream()
                .mapToDouble(r -> {
                    UUID exerciceId = UUID.fromString(r.get("exerciceId").toString());
                    String reponseEnfant = r.get("reponseEnfant").toString();
                    Exercise exercise = exerciseRepository.findById(exerciceId)
                            .orElseThrow(() -> new RuntimeException("Exercise not found"));
                    return calculateScore(reponseEnfant, exercise.getReponse(), exercise.getType());
                })
                .average().orElse(0.0);

        DifficulteEnum niveauInitial;
        if (avgScore < 40) niveauInitial = DifficulteEnum.FACILE;
        else if (avgScore < 75) niveauInitial = DifficulteEnum.MOYEN;
        else niveauInitial = DifficulteEnum.DIFFICILE;

        child.setNiveauActuel(niveauInitial);
        child.setDiagnosticFait(true);
        childRepository.save(child);

        return java.util.Map.of(
                "niveauInitial", niveauInitial,
                "avgScore", Math.round(avgScore * 10.0) / 10.0,
                "message", "Diagnostic terminé — niveau: " + niveauInitial
        );
    }

    // Voir historique sessions enfant
    public List<Session> getSessionsByChild(UUID childId) {
        Child child = childRepository.findById(childId)
                .orElseThrow(() -> new RuntimeException("Enfant not found"));
        return sessionRepository.findByChildOrderByCreatedAtDesc(child);
    }

    // Voir dernières 3 sessions
    public List<Session> getLastSessions(UUID childId) {
        Child child = childRepository.findById(childId)
                .orElseThrow(() -> new RuntimeException("Enfant not found"));
        return sessionRepository.findTop3ByChildOrderByCreatedAtDesc(child);
    }

    // ExerciseDTO — sans reponse
    public ExerciseDTO toDTO(Exercise exercise) {
        return ExerciseDTO.builder()
                .id(exercise.getId())
                .titre(exercise.getTitre())
                .type(exercise.getType())
                .difficulte(exercise.getDifficulte())
                .profilCible(exercise.getProfilCible())
                .contenu(exercise.getContenu())
                .imagePath(exercise.getImagePath())
                .audioPath(exercise.getAudioPath())
                .build();
    }

    // Calculer score selon type
    private Float calculateScore(String reponseEnfant, String reponseCorrecte, ExerciseTypeEnum  type) {
        if (reponseEnfant == null || reponseCorrecte == null) return 0f;

        String r1 = reponseEnfant.trim().toLowerCase();
        String r2 = reponseCorrecte.trim().toLowerCase();

        return switch (type) {
            case QCM, MEMORY-> r1.equals(r2) ? 100f : 0f;
            case SEQUENCE, DRAG_DROP,MATCHING -> {
                String[] rep = r1.split(",");
                String[] cor = r2.split(",");
                if (rep.length != cor.length) yield 0f;
                int correct = 0;
                for (int i = 0; i < cor.length; i++) {
                    if (rep[i].trim().equals(cor[i].trim())) correct++;
                }
                yield (float) correct / cor.length * 100f;
            }
            case TEXT -> {
                if (r1.equals(r2)) yield 100f;
                int maxLen = r2.length();
                if (maxLen == 0) yield 100f;
                int distance = levenshtein(r1, r2);
                float score = (1f - (float) distance / maxLen) * 100f;
                yield Math.max(0f, score);
            }
            default -> r1.equals(r2) ? 100f : 0f;
        };
    }

    // Levenshtein distance
    private int levenshtein(String s1, String s2) {
        int[][] dp = new int[s1.length() + 1][s2.length() + 1];
        for (int i = 0; i <= s1.length(); i++) dp[i][0] = i;
        for (int j = 0; j <= s2.length(); j++) dp[0][j] = j;
        for (int i = 1; i <= s1.length(); i++) {
            for (int j = 1; j <= s2.length(); j++) {
                if (s1.charAt(i-1) == s2.charAt(j-1))
                    dp[i][j] = dp[i-1][j-1];
                else
                    dp[i][j] = 1 + Math.min(dp[i-1][j-1],
                                Math.min(dp[i-1][j], dp[i][j-1]));
            }
        }
        return dp[s1.length()][s2.length()];
    }
}
