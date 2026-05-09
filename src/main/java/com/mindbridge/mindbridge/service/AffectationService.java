package com.mindbridge.mindbridge.service;

import com.mindbridge.mindbridge.model.*;
import com.mindbridge.mindbridge.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;
import org.springframework.transaction.annotation.Transactional;
@Service
@RequiredArgsConstructor
public class AffectationService {

    private final AffectationRepository affectationRepository;
    private final ChildRepository childRepository;
    private final UserRepository userRepository;

    // Affecter enfant à enseignant (Admin)
    @Transactional
    public Affectation assign(UUID childId, UUID enseignantId) {
        Child child = childRepository.findById(childId)
                .orElseThrow(() -> new RuntimeException("Enfant not found"));
        User enseignant = userRepository.findById(enseignantId)
                .orElseThrow(() -> new RuntimeException("Enseignant not found"));

        // Vérifier si affectation déjà existe
        if (affectationRepository.findByChildAndEnseignant(child, enseignant).isPresent()) {
            throw new RuntimeException("Affectation déjà existante");
        }

        Affectation affectation = Affectation.builder()
                .child(child)
                .enseignant(enseignant)
                .build();

        return affectationRepository.save(affectation);
    }

    // Supprimer affectation (Admin)
    public void remove(UUID affectationId) {
        affectationRepository.deleteById(affectationId);
    }

    // Voir enfants affectés à un enseignant
    public List<Child> getChildrenByEnseignant(UUID enseignantId) {
        User enseignant = userRepository.findById(enseignantId)
                .orElseThrow(() -> new RuntimeException("Enseignant not found"));
        return affectationRepository.findByEnseignant(enseignant)
                .stream()
                .map(Affectation::getChild)
                .toList();
    }

    // Voir enseignants d'un enfant
    public List<User> getEnseignantsByChild(UUID childId) {
        Child child = childRepository.findById(childId)
                .orElseThrow(() -> new RuntimeException("Enfant not found"));
        return affectationRepository.findByChild(child)
                .stream()
                .map(Affectation::getEnseignant)
                .toList();
    }

    // Voir toutes les affectations
    public List<Affectation> getAllAffectations() {
        return affectationRepository.findAll();
    }
}
