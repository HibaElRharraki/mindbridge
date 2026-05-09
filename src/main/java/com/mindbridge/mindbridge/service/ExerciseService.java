package com.mindbridge.mindbridge.service;

import com.mindbridge.mindbridge.model.*;
import com.mindbridge.mindbridge.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExerciseService {

    private final ExerciseRepository exerciseRepository;
    private final UserRepository userRepository;

    private final String uploadDir = "src/main/resources/static/images/";

    // Créer exercice (Admin — direct ACTIF)
    public Exercise createExercise(UUID adminId, String titre, ExerciseTypeEnum type,
                                    DifficulteEnum difficulte, ProfilEnum profilCible,
                                    String contenu, String reponse, MultipartFile image,MultipartFile audio ) {
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        String imagePath = saveImage(image, profilCible);
        String audioPath = saveAudio(audio, profilCible);

        Exercise exercise = Exercise.builder()
                .proposedBy(admin)
                .titre(titre)
                .type(type)
                .difficulte(difficulte)
                .profilCible(profilCible)
                .contenu(contenu)
                .reponse(reponse)
                .imagePath(imagePath)
                .audioPath(audioPath) 
                .status(StatusEnum.ACTIF)
                .build();

        return exerciseRepository.save(exercise);
    }

    // Proposer exercice (Enseignant — EN_ATTENTE)
    public Exercise proposeExercise(UUID enseignantId, String titre, ExerciseTypeEnum type,
                                     DifficulteEnum difficulte, ProfilEnum profilCible,
                                     String contenu, String reponse, MultipartFile image,MultipartFile audio) {
        User enseignant = userRepository.findById(enseignantId)
                .orElseThrow(() -> new RuntimeException("Enseignant not found"));

        String imagePath = saveImage(image, profilCible);
        String audioPath = saveAudio(audio, profilCible);

        Exercise exercise = Exercise.builder()
                .proposedBy(enseignant)
                .titre(titre)
                .type(type)
                .difficulte(difficulte)
                .profilCible(profilCible)
                .contenu(contenu)
                .reponse(reponse)
                .imagePath(imagePath)
                .audioPath(audioPath) 
                .status(StatusEnum.EN_ATTENTE)
                .build();

        return exerciseRepository.save(exercise);
    }

    // Valider exercice (Admin)
    public Exercise validateExercise(UUID exerciseId) {
        Exercise exercise = getExerciseById(exerciseId);
        exercise.setStatus(StatusEnum.ACTIF);
        return exerciseRepository.save(exercise);
    }

    // Rejeter exercice (Admin)
    public void rejectExercise(UUID exerciseId) {
        Exercise exercise = getExerciseById(exerciseId);
        exercise.setStatus(StatusEnum.REJETE);
        exerciseRepository.save(exercise);
    }

    // Voir tous les exercices EN_ATTENTE (Admin)
    public List<Exercise> getPendingExercises() {
        return exerciseRepository.findByStatus(StatusEnum.EN_ATTENTE);
    }

    // Voir tous les exercices ACTIF
    public List<Exercise> getActiveExercises() {
        return exerciseRepository.findByStatus(StatusEnum.ACTIF);
    }

    // Voir exercices par profil + difficulté (pour session enfant)
    public List<Exercise> getExercisesForChild(ProfilEnum profil, DifficulteEnum difficulte) {
        return exerciseRepository.findByProfilCibleAndDifficulteAndStatus(
                profil, difficulte, StatusEnum.ACTIF);
    }

    // Voir exercices proposés par enseignant
    public List<Exercise> getExercisesByEnseignant(UUID enseignantId) {
        User enseignant = userRepository.findById(enseignantId)
                .orElseThrow(() -> new RuntimeException("Enseignant not found"));
        return exerciseRepository.findByProposedBy(enseignant);
    }

    public void deleteRejectedExercise(UUID exerciseId, UUID enseignantId) {
       Exercise exercise = getExerciseById(exerciseId);
       if (!exercise.getProposedBy().getId().equals(enseignantId)) {
            throw new RuntimeException("Vous ne pouvez pas supprimer cet exercice");
        }
        if (exercise.getStatus() != StatusEnum.REJETE) {
             throw new RuntimeException("Vous pouvez supprimer uniquement les exercices rejetés");
        }
        exerciseRepository.deleteById(exerciseId);
    }

    // Modifier exercice (Admin)
    public Exercise updateExercise(UUID exerciseId, String titre,
                                    String contenu, String reponse) {
        Exercise exercise = getExerciseById(exerciseId);
        exercise.setTitre(titre);
        exercise.setContenu(contenu);
        exercise.setReponse(reponse);
        return exerciseRepository.save(exercise);
    }

    // Supprimer exercice (Admin)
    public void deleteExercise(UUID exerciseId) {
        exerciseRepository.deleteById(exerciseId);
    }

    // Voir exercice par ID
    public Exercise getExerciseById(UUID exerciseId) {
        return exerciseRepository.findById(exerciseId)
                .orElseThrow(() -> new RuntimeException("Exercise not found"));
    }

    // Sauvegarder image
    private String saveImage(MultipartFile image, ProfilEnum profil) {
        if (image == null || image.isEmpty()) return null;
        try {
            String dir = uploadDir + profil.name().toLowerCase() + "/";
            Files.createDirectories(Paths.get(dir));
            String filename = UUID.randomUUID() + "_" + image.getOriginalFilename();
            Path path = Paths.get(dir + filename);
            Files.write(path, image.getBytes());
            return dir + filename;
        } catch (IOException e) {
            throw new RuntimeException("Erreur upload image: " + e.getMessage());
        }
    }

    private String saveAudio(MultipartFile audio, ProfilEnum profil) {
    if (audio == null || audio.isEmpty()) return null;
       try {
        String dir = "src/main/resources/static/audio/" + 
                     profil.name().toLowerCase() + "/";
        Files.createDirectories(Paths.get(dir));
        String filename = UUID.randomUUID() + "_" + audio.getOriginalFilename();
        Path path = Paths.get(dir + filename);
        Files.write(path, audio.getBytes());
        return dir + filename;
      } catch (IOException e) {
        throw new RuntimeException("Erreur upload audio: " + e.getMessage());
      }
    }
}