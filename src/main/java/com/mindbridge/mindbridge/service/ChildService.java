package com.mindbridge.mindbridge.service;

import com.mindbridge.mindbridge.model.*;
import com.mindbridge.mindbridge.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChildService {

    private final ChildRepository childRepository;
    private final UserRepository userRepository;

    // Créer profil enfant
    public Child createChild(UUID parentId, String nom, Integer age,
                              ProfilEnum profil) {
        User parent = userRepository.findById(parentId)
                .orElseThrow(() -> new RuntimeException("Parent not found"));

        Child child = Child.builder()
                .parent(parent)
                .nom(nom)
                .age(age)
                .profil(profil)
                .niveauActuel(DifficulteEnum.FACILE)
                .diagnosticFait(false)
                .build();

        return childRepository.save(child);
    }

    // Voir tous les enfants d'un parent
    public List<Child> getChildrenByParent(UUID parentId) {
        User parent = userRepository.findById(parentId)
                .orElseThrow(() -> new RuntimeException("Parent not found"));
        return childRepository.findByParent(parent);
    }

    // Voir un enfant par ID
    public Child getChildById(UUID childId) {
        return childRepository.findById(childId)
                .orElseThrow(() -> new RuntimeException("Enfant not found"));
    }

    // Modifier profil enfant
    public Child updateChild(UUID childId, String nom, Integer age) {
        Child child = getChildById(childId);
        child.setNom(nom);
        child.setAge(age);
        return childRepository.save(child);
    }

    // Supprimer profil enfant
    public void deleteChild(UUID childId) {
        childRepository.deleteById(childId);
    }



    // Mettre à jour niveau actuel
    public Child updateNiveau(UUID childId, DifficulteEnum niveau) {
        Child child = getChildById(childId);
        child.setNiveauActuel(niveau);
        return childRepository.save(child);
    }

    // Voir tous les enfants (Admin)
    public List<Child> getAllChildren() {
        return childRepository.findAll();
    }

// Voir enfants par enseignant (Enseignant)
    public List<Child> getChildrenByEnseignant(UUID enseignantId) {
        User enseignant = userRepository.findById(enseignantId)
            .orElseThrow(() -> new RuntimeException("Enseignant not found"));
        return childRepository.findByEnseignant(enseignant);
    }
}
